package org.keepchildreninschool.danak.feature.asset_management.domain.repository

import kotlinx.coroutines.flow.Flow
import org.keepchildreninschool.danak.feature.asset_management.data.model.AssetsDownloadStatus
import org.keepchildreninschool.danak.feature.asset_management.domain.model.AssetsDeliveryType

interface AssetManagementRepository {
    /**
     * Returns delivery type of assets.
     *
     * @return
     */
    fun getAssetsDeliveryType(): AssetsDeliveryType

    /**
     * Return true if all assets are available on this device.
     *
     * @return
     */
    fun isAssetsAvailableOnDevice(): Boolean

    /**
     * Return true if offline installation is available
     *
     * @return
     */
    fun isOfflineInstallationAvailable(): Boolean

    /**
     * Starts offline installation of assets.
     *
     * @return a flow which emits installation status.
     */
    fun startOfflineInstallation(): Flow<AssetsDownloadStatus>

    /**
     * Starts online installation of assets.
     *
     * @return a flow which emits installation status.
     */
    fun startOnlineInstallation(): Flow<AssetsDownloadStatus>
}