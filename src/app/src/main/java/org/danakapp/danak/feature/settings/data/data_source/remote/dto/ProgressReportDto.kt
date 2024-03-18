package org.danakapp.danak.feature.settings.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProgressReportDto(
    @Json(name = "tabletId") val deviceUniversalId: Long?,
    @Json(name = "tablet") val androidId: String,
    @Json(name = "users") val users: List<UserDto>
)
