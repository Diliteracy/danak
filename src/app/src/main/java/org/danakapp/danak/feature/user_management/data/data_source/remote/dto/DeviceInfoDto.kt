package org.danakapp.danak.feature.user_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DeviceInfoDto(
    @Json(name = "identifier") val deviceIdentifier: String?,
)
