package org.danakapp.danak.feature.settings.domain.model

data class AdvancedSettingsQuestion(
    val question: String,
    val answers: List<String>
)
