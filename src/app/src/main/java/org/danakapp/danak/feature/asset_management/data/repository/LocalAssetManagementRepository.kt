package org.danakapp.danak.feature.asset_management.data.repository

import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import java.net.URI
import javax.inject.Inject

/**
 * This class is responsible for managing local assets.
 * @param assetsExtraDataManager An instance of AssetsExtraDataManager used for storing and managing extra assets data.
 */
class LocalAssetManagementRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager
) : AssetManagementRepository {
    /**
     * Returns a list of available assets delivery types.
     * @return A list of AssetsDeliveryType objects representing the available delivery types.
     */
    override fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType> {
        return buildList {
            add(AssetsDeliveryType.HTTP2)
            if (BuildConfig.FLAVOR.lowercase().contains("dev")) add(AssetsDeliveryType.DEV)
            if (AssetUtils.isFileExistsInExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")) {
                add(AssetsDeliveryType.DEVICE_STORAGE)
            }
        }
    }

    /**
     * Sets the zip file for offline assets installation.
     *
     * @param zipFileURI The URI of the zip file.
     */
    override fun setOfflineAssetsZipFile(zipFileURI: URI) {
        assetsExtraDataManager.offlineZipFileURI = zipFileURI.toString()
    }
}