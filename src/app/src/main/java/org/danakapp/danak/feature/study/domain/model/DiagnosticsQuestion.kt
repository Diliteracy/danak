package org.danakapp.danak.feature.study.domain.model

data class DiagnosticsQuestion(
    val eventId: String,
    val parameters: List<String>,
    val correctAnswers: List<String>,
    val result: DiagnosticsQuestionResult
)

enum class DiagnosticsQuestionResult {
    CORRECT, WRONG, TIMEOUT
}
