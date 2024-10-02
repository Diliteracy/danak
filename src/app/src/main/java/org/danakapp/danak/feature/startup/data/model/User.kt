package org.danakapp.danak.feature.startup.data.model

data class User(
    val universalId: Long?,
    val firstName: String,
    val lastName: String,
    val isArchived: Boolean
)
