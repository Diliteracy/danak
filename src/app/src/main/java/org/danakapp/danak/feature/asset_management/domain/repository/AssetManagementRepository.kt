package org.danakapp.danak.feature.asset_management.domain.repository

import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import java.net.URI

interface AssetManagementRepository {
    /**
     * Returns available asset delivery types.
     *
     * @return list of asset delivery types
     */
    fun getAvailableAssetsDeliveryTypes(): List<AssetsDeliveryType>

    /**
     * Sets the zip file for offline assets installation.
     *
     * @param zipFileURI The URI of the zip file.
     */
    fun setOfflineAssetsZipFile(zipFileURI: URI)
}