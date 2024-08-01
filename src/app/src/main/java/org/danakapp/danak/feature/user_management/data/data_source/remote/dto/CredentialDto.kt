package org.danakapp.danak.feature.user_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CredentialDto(
    @Json(name = "username") val userName: String,
    @Json(name = "password") val password: String,
    @Json(name = "rememberMe") val rememberMe: Boolean = true
)
