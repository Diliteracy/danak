package org.keepchildreninschool.danak.feature.asset_management.domain.model

data class AssetsInstallationStatus(
    val progress: Int = 0,
    val totalItems: Int = 0,
    val doneItems: Int = 0
)
