package org.danakapp.danak.feature.asset_management.domain.repository

import kotlinx.coroutines.flow.Flow
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationStatus

interface AssetDeliveryRepository {
    /**
     * Returns delivery type of assets.
     *
     * @return The delivery type for assets.
     */
    fun getAssetsDeliveryType(): AssetsDeliveryType

    /**
     * Retrieves information about assets needed and already existing assets on device that are not
     * needed anymore in current installation.
     *
     * @return list containing information about all needed or unneeded assets
     */
    suspend fun retrieveAssetsInfo(): List<AssetInfo>

    /**
     * Installs assets to device storage.
     *
     * @param assets list containing information about assets to be installed.
     * @return a flow with assets' installation status
     */
    suspend fun installAssets(assets: List<AssetInfo>): Flow<AssetsInstallationStatus>

    /**
     * Deletes assets from device storage.
     *
     * @param assets list containing information about assets to be deleted.
     */
    suspend fun deleteAssets(assets: List<AssetInfo>)
}