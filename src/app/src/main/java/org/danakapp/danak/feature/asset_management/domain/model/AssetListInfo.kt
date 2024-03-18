package org.danakapp.danak.feature.asset_management.domain.model

data class AssetListInfo(
    val neededAssets: List<AssetInfo>,
    val unneededAssets: List<AssetInfo>
)
