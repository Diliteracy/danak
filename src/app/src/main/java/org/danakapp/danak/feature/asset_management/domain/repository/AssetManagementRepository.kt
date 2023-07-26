package org.danakapp.danak.feature.asset_management.domain.repository

import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType

interface AssetManagementRepository {
    /**
     * Return true if all assets are available on this device.
     *
     * @return true if asset is ready and return false if asset are nt ready
     */
    fun areAssetsReady(): Boolean

    /**
     * Returns available asset delivery types.
     *
     * @return list of asset delivery types
     */
    fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType>
}