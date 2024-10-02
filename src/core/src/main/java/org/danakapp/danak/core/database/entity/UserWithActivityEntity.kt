package org.danakapp.danak.core.database.entity

data class UserWithActivityEntity(
    val userUniversalId: Long?,
    val userFirstName: String,
    val userLastName: String,
    val userIsArchived: Boolean,
    val persianListName: String,
    val uniqueListName: String,
    val totalUnits: Int,
    val completedUnits: Int
)
