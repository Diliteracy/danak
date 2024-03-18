package org.danakapp.danak.feature.asset_management.domain.repository

import kotlinx.coroutines.flow.Flow
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsDeliveryType
import org.danakapp.danak.feature.asset_management.domain.model.AssetListInfo
import org.danakapp.danak.feature.asset_management.domain.model.AssetsInstallationState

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
     * @return object containing needed and unneeded assets info.
     */
    suspend fun retrieveAssetsInfo(): AssetListInfo

    /**
     * Installs assets to device storage.
     *
     * @param assets list containing information about assets to be installed.
     * @return a flow with assets' installation status
     */
    suspend fun installAssets(assets: List<AssetInfo>): Flow<AssetsInstallationState>

    /**
     * Deletes assets from device storage.
     *
     * @param assets list containing information about assets to be deleted.
     */
    suspend fun deleteAssets(assets: List<AssetInfo>)
}