package org.danakapp.danak.feature.settings.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ActivityDto(
    @Json(name = "uniqueName") val uniqueListName: String,
    @Json(name = "listName") val persianListName: String,
    @Json(name = "total") val totalUnitsCount: Int,
    @Json(name = "completed") val completedUnitsCount: Int,
    @Json(name = "versionName") val appVersionName: String?,
    @Json(name = "id") val id: Int? = null
)
