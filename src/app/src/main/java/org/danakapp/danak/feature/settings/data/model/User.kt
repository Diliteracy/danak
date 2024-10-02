package org.danakapp.danak.feature.settings.data.model

data class User(
    val universalId: Long?,
    val firstName: String,
    val lastName: String,
    val isArchived: Boolean
)
