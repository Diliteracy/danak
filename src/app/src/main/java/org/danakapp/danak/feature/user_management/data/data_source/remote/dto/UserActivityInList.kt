package org.danakapp.danak.feature.user_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserActivityInList(
    @Json(name = "uniqueName") val listUniqueName: String,
    @Json(name = "total") val totalUnitsCount: Int,
    @Json(name = "completed") val completedUnitsCount: Int
)
