package org.danakapp.danak.feature.asset_management.domain.model

data class AssetInfo(
    val checksum: String,
    val path: String,
    val size: Long,
    val shouldDelete: Boolean
)
