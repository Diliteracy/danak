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

/**
 * A class that represents the device storage asset delivery repository.
 * This class is responsible for managing assets stored on the device, such as retrieving asset information, installing needed assets, and deleting unneeded assets.
 *
 * @property assetsExtraDataManager The manager for handling extra data related to assets.
 * @property unitExtraDataManager The manager for handling extra data related to units.
 *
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
     * @return A list of {@link AssetInfo} objects containing information about the assets.
     *
     * @throws IOException if an error occurs while reading the zip file containing the assets.
     * @throws JsonSyntaxException if an error occurs while parsing the JSON asset information.
     */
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

        val zipFile =
            AssetUtils.getFileFromExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")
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


    /**
     * Installs the needed assets on the device.
     *
     * @param assets A list of {@link AssetInfo} objects containing information about the assets to be installed.
     *
     * @throws IOException if an error occurs while extracting the assets from the zip file.
     * @throws CancellationException if the installation process is cancelled.
     */
    override suspend fun installNeededAssets(assets: List<AssetInfo>) = channelFlow {
        var assetsInstallationStatus = AssetsInstallationStatus(0, 0)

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


    /**
     * Deletes the unneeded assets from the device.
     *
     * @param assets A list of {@link AssetInfo} objects containing information about the assets to be deleted.
     */
    override suspend fun deleteUnneededAssets(assets: List<AssetInfo>) {
        // delete all asset files on device
        AssetUtils.assetsRoot.deleteRecursively()
        AssetUtils.assetsRoot.mkdirs()

        // remove assets' info from shared preferences
        assetsExtraDataManager.removeAllAssetsFromAvailableAssetsOnDevice()
        assetsExtraDataManager.removeAllAssetsFromUnNeededAssets()
    }
}