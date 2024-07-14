package org.danakapp.danak.feature.user_management.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserActivitiesDto(
    @Json(name = "id") val userUniversalId: Long,
    @Json(name = "firstName") val userFirstName: String,
    @Json(name = "lastName") val userLastName: String,
    @Json(name = "activities") val activities: List<UserActivityInList>
)
