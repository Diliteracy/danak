package org.danakapp.danak.feature.settings.domain.model

data class ProgressReport(
    val deviceUniversalId: Long?,
    val androidId: String,
    val users: List<User>
)

data class User(
    val universalId: Long?,
    val firstName: String,
    val lastName: String,
    val isArchived: Boolean,
    val activities: List<Activity>
)

data class Activity(
    val id: Int?,
    val uniqueListName: String,
    val persianListName: String,
    val totalUnitsCount: Int,
    val completedUnitsCount: Int,
    val appVersionName: String?
)

