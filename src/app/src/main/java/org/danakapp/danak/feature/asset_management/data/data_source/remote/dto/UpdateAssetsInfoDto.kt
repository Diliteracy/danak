package org.danakapp.danak.feature.asset_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateAssetsInfoDto(
    @Json(name = "updates") val updates: List<AssetInfoDto>,
    @Json(name = "deletes") val deletes: List<AssetInfoDto>,
    @Json(name = "updateSize") val updateSize: Long,
    @Json(name = "deleteSize") val deleteSize: Long
)
