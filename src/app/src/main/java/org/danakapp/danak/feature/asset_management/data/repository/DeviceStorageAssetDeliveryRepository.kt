package org.danakapp.danak.feature.asset_management.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetFile
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.FirstInstallationAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationStatus
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import java.io.File
import javax.inject.Inject

class DeviceStorageAssetDeliveryRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetDeliveryRepository {
    override fun getAssetsDeliveryType() = AssetsDeliveryType.DEVICE_STORAGE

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

        val zipFile = AssetUtils.getFileFromExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")
        val assetsInfoString = AssetUtils.readTextFileFromZipFile(
            zipFile = zipFile,
            zipPassword = BuildConfig.ASSETS_PASSWORD,
            filePath = "D_${BuildConfig.VERSION_CODE}.json"
        )
        val gson = Gson()
        val type = object : TypeToken<FirstInstallationAssetsInfoDto>() {}.type
        val assetsInfo = gson.fromJson<FirstInstallationAssetsInfoDto>(assetsInfoString, type)

        assetsExtraDataManager.totalAssetsSize = assetsInfo.size
        assetsExtraDataManager.addAssetsToNeededAssets(
            assetsInfo.files.map {
                AssetFile(path = it.path, checksum = it.checksum)
            }
        )
        assetsExtraDataManager.addAssetsToUnneededAssets(
            assetsExtraDataManager.availableAssetsOnDevice
        )
        assetsExtraDataManager.removeAllAssetsFromAvailableAssetsOnDevice()

        return assetsInfo.files.map { it.toAssetInfo(shouldDelete = false) }
    }

    override suspend fun installNeededAssets(assets: List<AssetInfo>) = channelFlow {
        var assetsInstallationStatus = AssetsInstallationStatus(0, 0)

        val zipFile = AssetUtils.getFileFromExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")
        AssetUtils.extractDirectoryFromZipFile(
            zipFile = zipFile,
            zipPassword = BuildConfig.ASSETS_PASSWORD,
            directoryPath = "${BuildConfig.VERSION_CODE}/",
            destinationPath = AssetUtils.assetsRoot.absolutePath
        ).collectLatest {
            when (it) {
                is AssetUtils.ExtractProgress.InProgress -> {
                    assetsInstallationStatus =
                        assetsInstallationStatus.copy(
                            percentage = it.progressPercentage.toFloat()
                        )
                    send(assetsInstallationStatus)
                }
                AssetUtils.ExtractProgress.Completed -> {
                    assetsExtraDataManager.addAssetsToAvailableAssetsOnDevice(
                        assetsExtraDataManager.neededAssets
                    )
                    assetsExtraDataManager.removeAllAssetsFromNeededAssets()
                    assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
                    zipFile.delete()
                    unitExtraDataManager.setShouldUpdateUnitsInDb(true)
                    this.close()
                }
                is AssetUtils.ExtractProgress.Failed -> {
                    throw it.error
                }
                AssetUtils.ExtractProgress.Cancelled -> {
                    this.close()
                }
            }
        }
    }

    override suspend fun deleteUnneededAssets(assets: List<AssetInfo>) {
        assetsExtraDataManager.unneededAssets.forEach {
            val filePath = it.path.substringAfter("/")
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
            assetsExtraDataManager.removeAssetFromAvailableAssetsOnDevice(it)
            assetsExtraDataManager.removeAssetFromUnneededAssets(it)
        }
    }
}