package org.danakapp.danak.feature.startup.domain.model

import kotlin.collections.List

data class ProgressReport(
    val deviceUniversalId: Long?,
    val androidId: String,
    val users: List<ProgressReportUser>
)

data class ProgressReportUser(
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
