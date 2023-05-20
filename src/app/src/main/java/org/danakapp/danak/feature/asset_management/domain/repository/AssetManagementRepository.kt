package org.danakapp.danak.feature.asset_management.domain.repository

import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType

interface AssetManagementRepository {
    /**
     * Return true if all assets are available on this device.
     *
     * @return
     */
    fun areAssetsReady(): Boolean

    /**
     * Returns available asset delivery types.
     *
     * @return list of asset delivery types
     */
    fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType>
}