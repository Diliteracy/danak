package org.danakapp.danak.feature.asset_management.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.RequiredAssetsInfoDto
import org.danakapp.danak.feature.asset_management.data.toAssetFile
import org.danakapp.danak.feature.asset_management.data.toAssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetListInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState
import org.danakapp.danak.feature.asset_management.domain.repository.AssetDeliveryRepository
import javax.inject.Inject

/**
 * A class that represents the device storage asset delivery repository.
 * This class is responsible for managing assets stored on the device, such as retrieving asset information, installing needed assets, and deleting unneeded assets.
 *
 * @property assetsExtraDataManager The manager for handling extra data related to assets.
 * @property unitExtraDataManager The manager for handling extra data related to units.
 */
class DeviceStorageAssetDeliveryRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : AssetDeliveryRepository {


    /**
     * Returns the type of assets delivery used by this repository.
     *
     * @return The device storage assets delivery type.
     */
    override fun getAssetsDeliveryType() = AssetsDeliveryType.DEVICE_STORAGE


    /**
     * Retrieves asset information for needed and unneeded assets stored on the device.
     *
     * @return object containing information about the assets.
     */
    override suspend fun retrieveAssetsInfo(): AssetListInfo {
        val storedNeededAssetsInfo = assetsExtraDataManager.neededAssets
        val storedUnneededAssetsInfo = assetsExtraDataManager.unneededAssets
        if (storedNeededAssetsInfo.isNotEmpty() || storedUnneededAssetsInfo.isNotEmpty()) {
            return AssetListInfo(
                neededAssets = storedNeededAssetsInfo.map {
                    it.toAssetInfo()
                },
                unneededAssets = storedUnneededAssetsInfo.map {
                    it.toAssetInfo()
                }
            )
        }

        val zipFile =
            AssetUtils.getFileFromExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")
        val assetsInfoString = AssetUtils.readTextFileFromZipFile(
            zipFile = zipFile,
            zipPassword = BuildConfig.ASSETS_PASSWORD,
            filePath = "D_${BuildConfig.VERSION_CODE}.json"
        )
        val gson = Gson()
        val type = object : TypeToken<RequiredAssetsInfoDto>() {}.type
        val assetsInfo = gson.fromJson<RequiredAssetsInfoDto>(assetsInfoString, type)

        assetsExtraDataManager.totalAssetsSize = assetsInfo.size
        assetsExtraDataManager.addAssetsToNeededAssets(
            assetsInfo.files.map {
                it.toAssetFile()
            }
        )

        return AssetListInfo(
            neededAssets = assetsInfo.files.map { it.toAssetInfo() },
            unneededAssets = emptyList()
        )
    }


    /**
     * Installs the needed assets on the device.
     */
    override suspend fun installAssets(assets: List<AssetInfo>) = channelFlow {
        val zipFile =
            AssetUtils.getFileFromExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")
        AssetUtils.extractDirectoryFromZipFile(
            zipFile = zipFile,
            zipPassword = BuildConfig.ASSETS_PASSWORD,
            directoryPath = "${BuildConfig.VERSION_CODE}/",
            destinationPath = AssetUtils.assetsRoot.absolutePath
        ).collectLatest {
            when (it) {
                is AssetUtils.ExtractProgress.InProgress -> {
                    send(
                        AssetsInstallationState.Installing(
                            percentage = it.progressPercentage.toFloat()
                        )
                    )
                }

                AssetUtils.ExtractProgress.Completed -> {
                    assetsExtraDataManager.removeAllAssetsFromNeededAssets()
                    assetsExtraDataManager.lastInstalledVersionCode = BuildConfig.VERSION_CODE
                    zipFile.delete()
                    unitExtraDataManager.setShouldUpdateUnitsInDb(true)
                    send(
                        AssetsInstallationState.Completed
                    )
                }

                is AssetUtils.ExtractProgress.Failed -> {
                    send(
                        AssetsInstallationState.Failed(it.error)
                    )
                }

                AssetUtils.ExtractProgress.Cancelled -> {
                    send(
                        AssetsInstallationState.Failed(Exception("Cancelled!"))
                    )
                }
            }
        }
    }


    /**
     * Deletes the unneeded assets from the device.
     */
    override suspend fun deleteAssets(assets: List<AssetInfo>) {
        withContext(Dispatchers.IO) {
            // delete all asset files on device
            AssetUtils.assetsRoot.deleteRecursively()
            AssetUtils.assetsRoot.mkdirs()

            // remove assets' info from shared preferences
            assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
        }
    }
}