package org.danakapp.danak.feature.asset_management.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.apache.commons.io.FileUtils
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.feature.asset_management.data.data_source.remote.AssetApiService
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.RequiredAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.toAssetFile
import org.danakapp.danak.feature.asset_management.data.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetListInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState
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
     * @return object containing needed and unneeded assets info.
     */
    override suspend fun retrieveAssetsInfo(): AssetListInfo {
        val currentVersionCode = BuildConfig.VERSION_CODE
        val lastRetrievedAssetsInfoVersionCode =
            assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode

        // retrieve assets info from cache if correct cache already exists.
        if (!assetsExtraDataManager.requiredAssets.isNullOrEmpty() &&
            lastRetrievedAssetsInfoVersionCode == currentVersionCode
        ) {
            return AssetListInfo(
                neededAssets = assetsExtraDataManager.neededAssets.map {
                    it.toAssetInfo()
                },
                unneededAssets = assetsExtraDataManager.unneededAssets.map {
                    it.toAssetInfo()
                }
            )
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

        if (requiredAssetsInfo.files.isEmpty()) {
            throw Exception("Cannot retrieve required assets.")
        }

        assetsExtraDataManager.removeAllAssetsFromRequiredAssets()
        assetsExtraDataManager.addAssetsToRequiredAssets(
            requiredAssetsInfo.files.map {
                it.toAssetFile()
            }
        )

        val assetsRootPath = AssetUtils.assetsRoot.absolutePath
        val assetsRootPathLength =
            if (assetsRootPath.endsWith("/")) assetsRootPath.length else assetsRootPath.length + 1

        // determine unneeded asset files on device according to required asset files, then cache it.
        val unneededAssetFiles = determineUnneededAssets(requiredAssetsInfo, assetsRootPathLength)

        assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
        assetsExtraDataManager.addAssetsToUnneededAssets(
            unneededAssetFiles.map { it.toAssetFile() }
        )

        // determine needed asset files that are not available on device according to
        // required asset files, then cache it.
        val (totalNeededAssetsSize, neededAssetFiles) = determineNeededAssets(
            requiredAssetsInfo,
            assetsRootPath
        )

        assetsExtraDataManager.removeAllAssetsFromNeededAssets()
        assetsExtraDataManager.addAssetsToNeededAssets(
            neededAssetFiles.map { it.toAssetFile() }
        )
        assetsExtraDataManager.totalAssetsSize = totalNeededAssetsSize
        assetsExtraDataManager.installedAssetsSize = 0

        assetsExtraDataManager.lastRetrievedAssetsInfoVersionCode = currentVersionCode

        return AssetListInfo(neededAssets = neededAssetFiles, unneededAssets = unneededAssetFiles)
    }

    /**
     * This function installs the needed assets by downloading them from the server and saving them to the device.
     * It takes in a list of [AssetInfo] objects and returns a Flow of [AssetsInstallationState] objects.
     * The [AssetsInstallationState] object contains information about the total size of needed assets, the size of installed assets and the progress of installation.
     *
     * @param assets The list of [AssetInfo] objects to be installed.
     * @return A Flow of [AssetsInstallationState] objects.
     */
    override suspend fun installAssets(assets: List<AssetInfo>) = channelFlow {
        val totalNeededAssetsSize = assetsExtraDataManager.totalAssetsSize
        var installedNeededAssetsSize = assetsExtraDataManager.installedAssetsSize
        send(AssetsInstallationState.Installing(totalNeededAssetsSize, installedNeededAssetsSize))

        val concurrentDownloadCount = 50
        val maxRetryCount = 5
        val retryDelayMillis = 1000L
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
                                        send(
                                            AssetsInstallationState.Installing(
                                                totalNeededAssetsSize,
                                                installedNeededAssetsSize
                                            )
                                        )
                                    }
                                    outputStream.flush()
                                }
                                if (destinationFile.md5() != assetInfo.checksum) {
                                    throw Exception("Checksum mismatch.")
                                }

                                assetsExtraDataManager.installedAssetsSize =
                                    installedNeededAssetsSize
                                val assetInfoPair = assetInfo.toAssetFile()
                                assetsExtraDataManager.removeAssetFromNeededAssets(assetInfoPair)
                                send(
                                    AssetsInstallationState.Installing(
                                        totalNeededAssetsSize,
                                        installedNeededAssetsSize
                                    )
                                )

                                break
                            } catch (e: Exception) {
                                installedNeededAssetsSize -= progressBytes
                                send(
                                    AssetsInstallationState.Installing(
                                        totalNeededAssetsSize,
                                        installedNeededAssetsSize
                                    )
                                )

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
                        send(
                            AssetsInstallationState.Failed(e)
                        )
                    } finally {
                        semaphore.release()
                    }
                }
            }
            deferredList.awaitAll()

            assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
            assetsExtraDataManager.installedAssetsSize = 0
            unitExtraDataManager.setShouldUpdateUnitsInDb(true)

            send(
                AssetsInstallationState.Completed
            )
        }
    }

    /**
     * This function deletes unneeded assets from the device.
     * @param assets A list of AssetInfo objects representing the assets to be deleted.
     */
    override suspend fun deleteAssets(assets: List<AssetInfo>) {
        withContext(Dispatchers.IO) {
            assets.forEach {
                val file = File(it.path)
                file.delete()
                val asset = it.toAssetFile()
                assetsExtraDataManager.removeAssetFromUnneededAssets(asset)
            }
        }
    }

    /**
     * Determines unneeded asset files on device according to required asset files.
     *
     * @param requiredAssetsInfo The required assets info retrieved from server.
     * @param assetsRootPathLength The length of assets root path on device.
     *
     * @return List of asset info that are unneeded.
     */
    private suspend fun determineUnneededAssets(
        requiredAssetsInfo: RequiredAssetsInfoDto,
        assetsRootPathLength: Int
    ): List<AssetInfo> {
        val unneededAssetFiles = mutableListOf<AssetInfo>()
        withContext(Dispatchers.IO) {
            val availableFiles = FileUtils
                .listFiles(AssetUtils.assetsRoot, null, true)
            val requiredFilesPaths =
                requiredAssetsInfo.files.map { it.path.substringAfter("/") }.toSet()

            availableFiles.asSequence()
                .map { it.absolutePath }
                .filter { it.substring(assetsRootPathLength) !in requiredFilesPaths }
                .mapTo(unneededAssetFiles) { filePath ->
                    AssetInfo(
                        checksum = "",
                        path = filePath,
                        size = 0
                    )
                }
        }
        return unneededAssetFiles
    }

    /**
     * Determines needed asset files on device according to required asset files.
     *
     * @param requiredAssetsInfo The required assets info retrieved from server.
     * @param assetsRootPath The assets root path on device.
     *
     * @return A Pair consisting a Long that is totalNeededAssetsSize and a list of AssetInfo that is needed assets.
     */
    private suspend fun determineNeededAssets(
        requiredAssetsInfo: RequiredAssetsInfoDto,
        assetsRootPath: String
    ): Pair<Long, List<AssetInfo>> {
        val mutex = Mutex() // For thread-safe operations on shared variables
        val fileChecker = CoroutineScope(Dispatchers.IO)

        var totalNeededAssetsSize = 0L
        val neededAssetFiles = mutableListOf<AssetInfo>()

        requiredAssetsInfo.files.asSequence()
            .map { assetFile ->
                assetFile to File(assetsRootPath, assetFile.path.substringAfter("/"))
            }
            .toList() // To fix the size of the sequence for concurrent processing
            .map { (assetFile, file) ->
                fileChecker.async {
                    val fileNeedsUpdate = withContext(Dispatchers.IO) {
                        !file.exists() || file.md5() != assetFile.checksum
                    }
                    if (fileNeedsUpdate) {
                        mutex.withLock {
                            totalNeededAssetsSize += assetFile.size
                            neededAssetFiles.add(assetFile.toAssetInfo())
                        }
                    }
                }
            }.forEach { it.await() } // Wait for all coroutines to complete
        fileChecker.coroutineContext.cancelChildren()

        return Pair(totalNeededAssetsSize, neededAssetFiles)
    }
}