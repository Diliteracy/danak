package org.danakapp.danak.feature.asset_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AssetDownloaderAuthenticationResponse(
    @Json(name = "id_token") val token: String
)
