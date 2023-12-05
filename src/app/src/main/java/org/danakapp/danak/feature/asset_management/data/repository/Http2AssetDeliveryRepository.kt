package org.danakapp.danak.feature.asset_management.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Semaphore
import org.apache.commons.io.FileUtils
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.cache.AssetFile
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.feature.asset_management.data.data_source.remote.AssetApiService
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationStatus
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import org.danakapp.danak.util.md5
import java.io.File
import java.io.InputStream
import javax.inject.Inject

/**
 * Http2AssetDeliveryRepository is an implementation of AssetDeliveryRepository
 * that retrieves assets from an HTTP2 server.
 *
 * @param assetApiService An instance of AssetApiService used to authenticate the asset downloader
 * @param downloadService An instance of DownloadService used to download the assets
 * @param assetsExtraDataManager An instance of AssetsExtraDataManager used to manage the extra data related to assets
 * @param unitExtraDataManager An instance of UnitExtraDataManager used to manage the extra data related to units
 */
class Http2AssetDeliveryRepository @Inject constructor(
    @Api private val assetApiService: AssetApiService,
    @Download private val downloadService: DownloadService,
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetDeliveryRepository {

    /**
     * Returns the delivery type of the assets, which is HTTP2 for this implementation.
     *
     * @return The delivery type of the assets
     */
    override fun getAssetsDeliveryType() = AssetsDeliveryType.HTTP2


    /**
     * Retrieves the information of the assets from the HTTP2 server.
     *
     * @return The list of AssetInfo objects containing the information of the assets
     */
    override suspend fun retrieveAssetsInfo(): List<AssetInfo> {
        val currentVersionCode = BuildConfig.VERSION_CODE
        val lastRetrievedAssetsInfoVersionCode =
            assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode

        // retrieve assets info from cache if correct cache already exists.
        if (lastRetrievedAssetsInfoVersionCode == currentVersionCode) {
            return assetsExtraDataManager.neededAssets.map {
                AssetInfo(checksum = it.checksum, path = it.path, shouldDelete = false)
            } + assetsExtraDataManager.unneededAssets.map {
                AssetInfo(checksum = it.checksum, path = it.path, shouldDelete = true)
            }
        }

        // retrieve and cache required assets for current version code from server.
        val assetDownloaderToken = assetApiService.authenticateAssetDownloader(
            AssetDownloaderCredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        ).token
        val requiredAssetsInfo = assetApiService.getAssetsInfo(
            token = "Bearer $assetDownloaderToken",
            versionCode = currentVersionCode
        )
        assetsExtraDataManager.removeAllAssetsFromRequiredAssets()
        assetsExtraDataManager.addAssetsToRequiredAssets(
            requiredAssetsInfo.files.map {
                AssetFile(path = it.path, checksum = it.checksum)
            }
        )

        // determine unneeded asset files on device according to required asset files, then cache it.
        val unneededAssetFiles = mutableListOf<AssetInfo>()
        val availableFiles = FileUtils
            .listFiles(AssetUtils.assetsRoot, null, true)
        for (file in availableFiles) {
            if (!requiredAssetsInfo.files.map { it.path.substringAfter("/") }
                    .contains(file.absolutePath.substringAfter(AssetUtils.assetsRoot.absolutePath))) {
                unneededAssetFiles.add(
                    AssetInfo(checksum = file.md5(), path = file.absolutePath, shouldDelete = true)
                )
            }
        }
        assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
        assetsExtraDataManager.addAssetsToUnneededAssets(
            unneededAssetFiles.map { AssetFile(path = it.path, checksum = it.checksum) }
        )

        // determine needed asset files that are not available on device according to
        // required asset files, then cache it.
        val neededAssetFiles = requiredAssetsInfo.files.filter { assetFile ->
            val filePath = assetFile.path.substringAfter("/")
            val file = File(AssetUtils.assetsRoot, filePath)
            !file.exists() || file.md5() != assetFile.checksum
        }.map {
            AssetInfo(checksum = it.checksum, path = it.path, shouldDelete = false)
        }
        assetsExtraDataManager.removeAllAssetsFromNeededAssets()
        assetsExtraDataManager.addAssetsToNeededAssets(
            neededAssetFiles.map { AssetFile(path = it.path, checksum = it.checksum) }
        )

        //
        assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode = currentVersionCode

        return unneededAssetFiles + neededAssetFiles
    }

    /**
     * This function installs the needed assets by downloading them from the server and saving them to the device.
     * It takes in a list of [AssetInfo] objects and returns a Flow of [AssetsInstallationStatus] objects.
     * The [AssetsInstallationStatus] object contains information about the total size of needed assets, the size of installed assets and the progress of installation.
     *
     * @param assets The list of [AssetInfo] objects to be installed.
     * @return A Flow of [AssetsInstallationStatus] objects.
     */
    override suspend fun installAssets(assets: List<AssetInfo>) = channelFlow {
        val totalNeededAssetsSize = assetsExtraDataManager.totalAssetsSize
        var installedNeededAssetsSize = assetsExtraDataManager.installedAssetsSize
        var assetsInstallationStatus =
            AssetsInstallationStatus(totalNeededAssetsSize, installedNeededAssetsSize)
        send(assetsInstallationStatus)

        val concurrentDownloadCount = 4
        val maxRetryCount = 5
        val retryDelayMillis = 5000L
        val ftpServers = listOf(Constants.DOWNLOAD_BASE_URL, Constants.DOWNLOAD_ALTERNATE_BASE_URL)

        val semaphore = Semaphore(concurrentDownloadCount)
        coroutineScope {
            val deferredList = assets.map { assetInfo ->
                async(Dispatchers.IO) {
                    semaphore.acquire()

                    try {
                        val filePath = assetInfo.path.substringAfter("/")
                        val destinationFile = File(AssetUtils.assetsRoot, filePath)
                        destinationFile.canonicalFile.parentFile?.mkdirs()

                        var retryCount = 0
                        while (true) {
                            var progressBytes = 0L
                            var inputStream: InputStream? = null
                            try {
                                val response = downloadService.downloadFile(
                                    url = "${ftpServers[retryCount % ftpServers.size]}${assetInfo.path}"
                                )

                                inputStream = response.byteStream()
                                destinationFile.outputStream().use { outputStream ->
                                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                                    var bytes = inputStream.read(buffer)
                                    while (bytes >= 0) {
                                        outputStream.write(buffer, 0, bytes)
                                        progressBytes += bytes
                                        bytes = inputStream.read(buffer)
                                        installedNeededAssetsSize += bytes
                                        assetsInstallationStatus =
                                            assetsInstallationStatus.copy(
                                                installedAssetsSize = installedNeededAssetsSize
                                            )
                                        send(assetsInstallationStatus)
                                    }
                                    outputStream.flush()
                                }
                                if (destinationFile.md5() != assetInfo.checksum) {
                                    throw Exception("Checksum mismatch.")
                                }

                                assetsExtraDataManager.installedAssetsSize =
                                    installedNeededAssetsSize
                                val assetInfoPair = AssetFile(
                                    path = assetInfo.path,
                                    checksum = assetInfo.checksum
                                )
                                assetsExtraDataManager.addAssetToAvailableAssetsOnDevice(
                                    assetInfoPair
                                )
                                assetsExtraDataManager.removeAssetFromNeededAssets(assetInfoPair)
                                assetsInstallationStatus = assetsInstallationStatus.copy(
                                    installedAssetsSize = installedNeededAssetsSize
                                )
                                send(assetsInstallationStatus)

                                break
                            } catch (e: Exception) {
                                installedNeededAssetsSize -= progressBytes
                                assetsInstallationStatus = assetsInstallationStatus.copy(
                                    installedAssetsSize = installedNeededAssetsSize
                                )
                                send(assetsInstallationStatus)

                                // retry this single download for several times
                                // before throwing the exception
                                retryCount += 1
                                if (retryCount >= maxRetryCount) {
                                    throw e
                                }
                                delay(retryDelayMillis)
                            } finally {
                                inputStream?.close()
                            }
                        }
                    } catch (e: Exception) {
                        throw e
                    } finally {
                        semaphore.release()
                    }
                }
            }
            deferredList.awaitAll()

            assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
            assetsExtraDataManager.installedAssetsSize = 0
            unitExtraDataManager.setShouldUpdateUnitsInDb(true)
        }
    }

    /**
     * This function deletes unneeded assets from the device.
     * @param assets A list of AssetInfo objects representing the assets to be deleted.
     */
    override suspend fun deleteAssets(assets: List<AssetInfo>) {
        assets.forEach {
            val file = File(it.path)
            file.delete()
            val asset = AssetFile(path = it.path, checksum = it.checksum)
            assetsExtraDataManager.removeAssetFromAvailableAssetsOnDevice(asset)
            assetsExtraDataManager.removeAssetFromUnneededAssets(asset)
        }
    }
}