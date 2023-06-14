package org.danakapp.danak.feature.asset_management.data.repository

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Semaphore
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.asset_management.data.data_source.remote.AssetApiService
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetDownloaderCredentialDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.FirstInstallationAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.UpdateAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationStatus
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import retrofit2.HttpException
import java.io.File
import javax.inject.Inject

class Http2AssetDeliveryRepository @Inject constructor(
    @Api private val assetApiService: AssetApiService,
    @Download private val downloadService: DownloadService,
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetDeliveryRepository {
    override fun getAssetsDeliveryType() = AssetsDeliveryType.HTTP2

    override suspend fun retrieveAssetsInfo(): List<AssetInfo> {
        val storedNeededAssetsInfo = assetsExtraDataManager.neededAssets
        val storedUnneededAssetsInfo = assetsExtraDataManager.unneededAssets
        if (storedNeededAssetsInfo.isNotEmpty() || storedUnneededAssetsInfo.isNotEmpty()) {
            return storedNeededAssetsInfo.map {
                AssetInfo(checksum = it.first, path = it.second, shouldDelete = false)
            } + storedUnneededAssetsInfo.map {
                AssetInfo(checksum = it.first, path = it.second, shouldDelete = true)
            }
        }

        var assetDownloaderToken = assetsExtraDataManager.assetDownloaderToken
            ?: assetApiService.authenticateAssetDownloader(
                AssetDownloaderCredentialDto(
                    userName = BuildConfig.ASSETS_API_USERNAME,
                    password = BuildConfig.ASSETS_API_PASSWORD
                )
            ).token.also { assetsExtraDataManager.assetDownloaderToken = it }

        val currentVersionCode = BuildConfig.VERSION_CODE
        val lastInstalledVersionCode = assetsExtraDataManager.lastInstalledVersionCode

        return if (lastInstalledVersionCode == -1) {
            var assetsInfo: FirstInstallationAssetsInfoDto
            try {
                assetsInfo = assetApiService.getAssetsInfo(
                    token = "Bearer $assetDownloaderToken",
                    versionCode = currentVersionCode
                )
            } catch (e: HttpException) {
                if (e.code() == 403) {
                    assetDownloaderToken = assetApiService.authenticateAssetDownloader(
                        AssetDownloaderCredentialDto(
                            userName = BuildConfig.ASSETS_API_USERNAME,
                            password = BuildConfig.ASSETS_API_PASSWORD
                        )
                    ).token.also { assetsExtraDataManager.assetDownloaderToken = it }
                    assetsInfo = assetApiService.getAssetsInfo(
                        token = "Bearer $assetDownloaderToken",
                        versionCode = currentVersionCode
                    )
                } else {
                    throw e
                }
            }

            assetsExtraDataManager.totalAssetsSize = assetsInfo.size
            assetsExtraDataManager.addAssetsToNeededAssets(
                assetsInfo.files.map {
                    Pair(it.checksum, it.path)
                }
            )

            assetsInfo.files.map { it.toAssetInfo(shouldDelete = false) }
        } else {
            var assetsInfo: UpdateAssetsInfoDto
            try {
                assetsInfo = assetApiService.getAssetsInfo(
                    token = "Bearer $assetDownloaderToken",
                    fromVersionCode = lastInstalledVersionCode,
                    toVersionCode = currentVersionCode
                )
            } catch (e: HttpException) {
                if (e.code() == 403) {
                    assetDownloaderToken = assetApiService.authenticateAssetDownloader(
                        AssetDownloaderCredentialDto(
                            userName = BuildConfig.ASSETS_API_USERNAME,
                            password = BuildConfig.ASSETS_API_PASSWORD
                        )
                    ).token.also { assetsExtraDataManager.assetDownloaderToken = it }
                    assetsInfo = assetApiService.getAssetsInfo(
                        token = "Bearer $assetDownloaderToken",
                        fromVersionCode = lastInstalledVersionCode,
                        toVersionCode = currentVersionCode
                    )
                } else {
                    throw e
                }
            }

            assetsExtraDataManager.totalAssetsSize = assetsInfo.updateSize
            assetsExtraDataManager.addAssetsToNeededAssets(
                assetsInfo.updates.map {
                    Pair(it.checksum, it.path)
                }
            )
            assetsExtraDataManager.addAssetsToUnneededAssets(
                assetsInfo.deletes.map {
                    Pair(it.checksum, it.path)
                }
            )

            assetsInfo.updates.map {
                it.toAssetInfo(shouldDelete = false)
            } + assetsInfo.deletes.map {
                it.toAssetInfo(
                    shouldDelete = true
                )
            }
        }
    }

    override suspend fun installNeededAssets(assets: List<AssetInfo>) = channelFlow {
        val totalNeededAssetsSize = assetsExtraDataManager.totalAssetsSize
        var installedNeededAssetsSize = assetsExtraDataManager.installedAssetsSize
        var assetsInstallationStatus =
            AssetsInstallationStatus(totalNeededAssetsSize, installedNeededAssetsSize)
        send(assetsInstallationStatus)

        val semaphore = Semaphore(100)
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
                        var progressBytes = 0L
                        try {
                            response.byteStream().use { inputStream ->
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
                                }
                            }
                            assetsExtraDataManager.installedAssetsSize = installedNeededAssetsSize
                            val assetInfoPair = Pair(assetInfo.checksum, assetInfo.path)
                            assetsExtraDataManager.addAssetToAvailableAssetsOnDevice(assetInfoPair)
                            assetsExtraDataManager.removeAssetFromNeededAssets(assetInfoPair)
                            assetsInstallationStatus = assetsInstallationStatus.copy(
                                installedAssetsSize = installedNeededAssetsSize
                            )
                            send(assetsInstallationStatus)
                        } catch (e: Exception) {
                            installedNeededAssetsSize -= progressBytes
                            assetsInstallationStatus = assetsInstallationStatus.copy(
                                installedAssetsSize = installedNeededAssetsSize
                            )
                            send(assetsInstallationStatus)
                            throw e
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
            val asset = Pair(it.checksum, it.path)
            assetsExtraDataManager.removeAssetFromAvailableAssetsOnDevice(asset)
            assetsExtraDataManager.removeAssetFromUnneededAssets(asset)
        }
    }
}