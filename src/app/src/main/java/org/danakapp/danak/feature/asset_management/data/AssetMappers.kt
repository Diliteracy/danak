package org.danakapp.danak.feature.asset_management.data

import org.danakapp.danak.core.cache.AssetFile
import org.danakapp.danak.feature.asset_management.data.data_source.remote.dto.AssetInfoDto
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo

fun AssetInfoDto.toAssetInfo() = AssetInfo(
    checksum = this.checksum,
    path = this.path,
    size = this.size
)

fun AssetInfoDto.toAssetFile() = AssetFile(
    checksum = this.checksum,
    path = this.path,
    size = this.size
)

fun AssetFile.toAssetInfo() = AssetInfo(
    checksum = this.checksum,
    path = this.path,
    size = this.size
)

fun AssetInfo.toAssetFile() = AssetFile(
    checksum = this.checksum,
    path = this.path,
    size = this.size
)