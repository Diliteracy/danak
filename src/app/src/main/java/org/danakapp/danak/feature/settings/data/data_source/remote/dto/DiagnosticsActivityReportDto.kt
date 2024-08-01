package org.danakapp.danak.feature.settings.data.data_source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DiagnosticsActivityReportDto(
    @Json(name = "tabletId") val deviceUniversalId: Long?,
    @Json(name = "androidId") val androidId: String,
    @Json(name = "activities") val activities: List<DiagnosticsActivityReportActivityDto>
)

@JsonClass(generateAdapter = true)
data class DiagnosticsActivityReportActivityDto(
    @Json(name = "userId") val userId: Long,
    @Json(name = "diagnosticsUnitId") val diagnosticsUnitId: String,
    @Json(name = "listName") val uniqueListName: String,
    @Json(name = "diagnosticsUnitStepInList") val diagnosticsUnitStepInList: Long,
    @Json(name = "totalQuestionsCount") val totalQuestionsCount: Int,
    @Json(name = "wrongQuestionsCount") val wrongQuestionsCount: Int,
    @Json(name = "doneTimestamp") val doneTimestamp: Long,
    @Json(name = "isDoneTimestampReliable") val isDoneTimestampReliable: Boolean,
    @Json(name = "questions") val questions: List<DiagnosticsActivityReportQuestionDto>
)

@JsonClass(generateAdapter = true)
data class DiagnosticsActivityReportQuestionDto(
    @Json(name = "eventId") val eventId: String,
    @Json(name = "parameters") val parameters: List<String>,
    @Json(name = "correctAnswers") val correctAnswers: List<String>,
    @Json(name = "result") val result: String
)
