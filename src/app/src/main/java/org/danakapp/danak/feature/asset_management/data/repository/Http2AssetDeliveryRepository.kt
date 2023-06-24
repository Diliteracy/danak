package org.danakapp.danak.feature.asset_management.data.repository

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.sync.Semaphore
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.asset.legacy.dbstorage.AssetService
import org.danakapp.danak.core.cache.AssetFile
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.feature.asset_management.data.data_source.remote.AssetApiService
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationStatus
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import java.io.File
import java.io.InputStream
import javax.inject.Inject

class Http2AssetDeliveryRepository @Inject constructor(
    @Api private val assetApiService: AssetApiService,
    @Download private val downloadService: DownloadService,
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager,
    private val assetService: AssetService
) : AssetDeliveryRepository {
    override fun getAssetsDeliveryType() = AssetsDeliveryType.HTTP2

    override suspend fun retrieveAssetsInfo(): List<AssetInfo> {
        val storedNeededAssetsInfo = assetsExtraDataManager.neededAssets
        val storedUnneededAssetsInfo = assetsExtraDataManager.unneededAssets
        if (storedNeededAssetsInfo.isNotEmpty() || storedUnneededAssetsInfo.isNotEmpty()) {
            return storedNeededAssetsInfo.map {
                AssetInfo(checksum = it.checksum, path = it.path, shouldDelete = false)
            } + storedUnneededAssetsInfo.map {
                AssetInfo(checksum = it.checksum, path = it.path, shouldDelete = true)
            }
        }

        val assetDownloaderToken = assetApiService.authenticateAssetDownloader(
            AssetDownloaderCredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        ).token

        val currentVersionCode = BuildConfig.VERSION_CODE
        val lastInstalledVersionCode = assetsExtraDataManager.lastInstalledVersionCode

        if (lastInstalledVersionCode == -1) {
            getLastInstalledVersionCodeFromLegacyDatabase()?.let {
                assetsExtraDataManager.lastInstalledVersionCode = it

                val assetsInfo = assetApiService.getAssetsInfo(
                    token = "Bearer $assetDownloaderToken",
                    versionCode = it
                )
                assetsExtraDataManager.totalAssetsSize = assetsInfo.size
                assetsExtraDataManager.addAssetsToAvailableAssetsOnDevice(
                    assetsInfo.files.map { assetInfo ->
                        AssetFile(path = assetInfo.path, checksum = assetInfo.checksum)
                    }
                )

                return retrieveUpdateAssetsInfo(
                    assetDownloaderToken,
                    lastInstalledVersionCode,
                    currentVersionCode
                )
            }

            return retrieveFirstInstallationAssetsInfo(assetDownloaderToken, currentVersionCode)
        } else {
            return retrieveUpdateAssetsInfo(
                assetDownloaderToken,
                lastInstalledVersionCode,
                currentVersionCode
            )
        }
    }

    override suspend fun installNeededAssets(assets: List<AssetInfo>) = channelFlow {
        val totalNeededAssetsSize = assetsExtraDataManager.totalAssetsSize
        var installedNeededAssetsSize = assetsExtraDataManager.installedAssetsSize
        var assetsInstallationStatus =
            AssetsInstallationStatus(totalNeededAssetsSize, installedNeededAssetsSize)
        send(assetsInstallationStatus)

        val concurrentDownloadCount = 4
        val maxRetryCount = 5
        val retryDelayMillis = 5000L

        val semaphore = Semaphore(concurrentDownloadCount)
        coroutineScope {
            val deferredList = assets.map { assetInfo ->
                async(Dispatchers.IO) {
                    semaphore.acquire()

                    try {
                        val filePath = assetInfo.path.substringAfter("/")
                        val destinationFile = File(AssetUtils.assetsRoot, filePath)
                        destinationFile.canonicalFile.parentFile?.mkdirs()
                        val response = downloadService.downloadFile(
                            url = "${Constants.DOWNLOAD_BASE_URL}${assetInfo.path}"
                        )

                        var retryCount = 0
                        while (true) {
                            var progressBytes = 0L
                            var inputStream: InputStream? = null
                            try {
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
            unitExtraDataManager.setShouldUpdateUnitsInDb(true)
        }
    }

    override suspend fun deleteUnneededAssets(assets: List<AssetInfo>) {
        assets.forEach {
            val filePath = it.path.substringAfter("/")
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
            val asset = AssetFile(path = it.path, checksum = it.checksum)
            assetsExtraDataManager.removeAssetFromAvailableAssetsOnDevice(asset)
            assetsExtraDataManager.removeAssetFromUnneededAssets(asset)
        }
    }

    private fun getLastInstalledVersionCodeFromLegacyDatabase(): Int? {
        return assetService.lastBundle?.version
    }

    private suspend fun retrieveFirstInstallationAssetsInfo(
        assetDownloaderToken: String,
        currentVersionCode: Int
    ): List<AssetInfo> {
        val assetsInfo = assetApiService.getAssetsInfo(
            token = "Bearer $assetDownloaderToken",
            versionCode = currentVersionCode
        )

        assetsExtraDataManager.totalAssetsSize = assetsInfo.size
        assetsExtraDataManager.addAssetsToNeededAssets(
            assetsInfo.files.map {
                AssetFile(path = it.path, checksum = it.checksum)
            }
        )

        return assetsInfo.files.map { it.toAssetInfo(shouldDelete = false) }
    }

    private suspend fun retrieveUpdateAssetsInfo(
        assetDownloaderToken: String,
        lastInstalledVersionCode: Int,
        currentVersionCode: Int
    ): List<AssetInfo> {
        val assetsInfo = assetApiService.getAssetsInfo(
            token = "Bearer $assetDownloaderToken",
            fromVersionCode = lastInstalledVersionCode,
            toVersionCode = currentVersionCode
        )

        assetsExtraDataManager.totalAssetsSize = assetsInfo.updateSize
        assetsExtraDataManager.addAssetsToNeededAssets(
            assetsInfo.updates.map {
                AssetFile(path = it.path, checksum = it.checksum)
            }
        )
        assetsExtraDataManager.addAssetsToUnneededAssets(
            assetsInfo.deletes.map {
                AssetFile(path = it.path, checksum = it.checksum)
            }
        )

        return assetsInfo.updates.map {
            it.toAssetInfo(shouldDelete = false)
        } + assetsInfo.deletes.map {
            it.toAssetInfo(
                shouldDelete = true
            )
        }
    }
}