package org.danakapp.danak.feature.settings.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserDto(
    @Json(name = "userId") val universalId: Long?,
    @Json(name = "firstName") val firstName: String,
    @Json(name = "lastName") val lastName: String,
    @Json(name = "archived") val isArchived: Boolean,
    @Json(name = "activity") val activities: List<ActivityDto>
)
