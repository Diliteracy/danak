package org.danakapp.danak.feature.asset_management.data.repository

import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.AssetsExtraDataManager
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.repository.AssetManagementRepository
import javax.inject.Inject

class LocalAssetManagementRepository @Inject constructor(
    private val assetsExtraDataManager: AssetsExtraDataManager
) : AssetManagementRepository {
    override fun areAssetsReady(): Boolean {
        return assetsExtraDataManager.neededAssets.isEmpty() &&
                assetsExtraDataManager.unneededAssets.isEmpty() &&
                assetsExtraDataManager.lastInstalledVersionCode == BuildConfig.VERSION_CODE
    }

    override fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType> {
        return buildList {
            add(AssetsDeliveryType.HTTP2)
            if (BuildConfig.FLAVOR.lowercase().contains("dev")) add(AssetsDeliveryType.DEV)
            if (AssetUtils.isFileExistsInExternalFilesDirectory("${BuildConfig.VERSION_CODE}.zip")) {
                add(AssetsDeliveryType.DEVICE_STORAGE)
            }
        }
    }
}