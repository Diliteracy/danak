package org.danakapp.danak.feature.asset_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FirstInstallationAssetsInfoDto(
    @Json(name = "size") val size: Long,
    @Json(name = "files") val files: List<AssetInfoDto>
)