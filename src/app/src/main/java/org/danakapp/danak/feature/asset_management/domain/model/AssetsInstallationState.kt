package org.danakapp.danak.feature.asset_management.domain.model

sealed class AssetsInstallationState {
    data class Installing(
        val totalAssetsSize: Long = 0,
        val installedAssetsSize: Long = 0,
        val percentage: Float = installedAssetsSize * 100f / totalAssetsSize
    ) : AssetsInstallationState()

    data class Failed(val throwable: Throwable) : AssetsInstallationState()

    object Completed : AssetsInstallationState()
}

