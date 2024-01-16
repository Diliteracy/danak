package org.danakapp.danak.feature.asset_management.domain.repository

import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType

interface AssetManagementRepository {
    /**
     * Returns available asset delivery types.
     *
     * @return list of asset delivery types
     */
    fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType>
}