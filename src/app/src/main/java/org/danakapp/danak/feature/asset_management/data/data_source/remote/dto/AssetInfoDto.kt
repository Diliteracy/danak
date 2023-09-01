package org.danakapp.danak.feature.asset_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import org.danakapp.danak.feature.asset_management.domain.model.AssetInfo

@JsonClass(generateAdapter = true)
data class AssetInfoDto(
    @Json(name = "checksum") val checksum: String,
    @Json(name = "path") val path: String
)

fun AssetInfoDto.toAssetInfo(shouldDelete: Boolean) = AssetInfo(
    checksum = this.checksum,
    path = this.path,
    shouldDelete = shouldDelete
)
