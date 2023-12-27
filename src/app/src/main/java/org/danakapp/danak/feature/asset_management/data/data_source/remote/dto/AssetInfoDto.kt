package org.danakapp.danak.feature.asset_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AssetInfoDto(
    @Json(name = "checksum") val checksum: String,
    @Json(name = "path") val path: String,
    @Json(name = "size") val size: Long
)
