package org.danakapp.danak.feature.settings.domain.model

import kotlin.collections.List

data class DiagnosticsActivityReportResult(
    val syncedActivitiesIds: List<Long>,
    val syncTimestamp: Long
)
