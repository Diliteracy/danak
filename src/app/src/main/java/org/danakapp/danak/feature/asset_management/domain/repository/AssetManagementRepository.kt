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

    /**
     * Checks if given file's checksum match the required offline assets installation's zip file.
     *
     * @param zipFileURI The URI of the zip file.
     * @return True if the checksum is matched with required one, false otherwise.
     */
    suspend fun isOfflineAssetsZipFileChecksumMatch(zipFileURI: URI): Boolean
}