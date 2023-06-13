package org.danakapp.danak.feature.asset_management.domain.model

data class AssetsInstallationStatus(
    val totalAssetsSize: Long = 0,
    val installedAssetsSize: Long = 0,
    val percentage: Float = installedAssetsSize * 100f / totalAssetsSize
)
