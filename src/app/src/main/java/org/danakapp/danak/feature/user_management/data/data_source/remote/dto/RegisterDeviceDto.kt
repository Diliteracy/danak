package org.danakapp.danak.feature.user_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterDeviceDto(
    @Json(name = "name") val androidId: String,
    @Json(name = "identifier") val deviceId: String,
    @Json(name = "model") val deviceModel: String
)
