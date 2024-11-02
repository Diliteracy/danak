package org.danakapp.danak.feature.settings.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import org.danakapp.danak.feature.settings.domain.model.Activity
import org.danakapp.danak.feature.settings.domain.model.ProgressReport
import org.danakapp.danak.feature.settings.domain.model.User

@JsonClass(generateAdapter = true)
data class ProgressReportDto(
    @Json(name = "tabletId") val deviceUniversalId: Long?,
    @Json(name = "tablet") val androidId: String,
    @Json(name = "users") val users: List<UserDto>
)

fun ProgressReportDto.toProgressReport() = ProgressReport(
    deviceUniversalId = this.deviceUniversalId,
    androidId = this.androidId,
    users = this.users.map { user ->
        User(
            universalId = user.universalId,
            firstName = user.firstName,
            lastName = user.lastName,
            isArchived = user.isArchived,
            activities = user.activities.map { activity ->
                Activity(
                    id = activity.id,
                    uniqueListName = activity.uniqueListName,
                    persianListName = activity.persianListName,
                    totalUnitsCount = activity.totalUnitsCount,
                    completedUnitsCount = activity.completedUnitsCount,
                    appVersionName = activity.appVersionName
                )
            }
        )
    }
)