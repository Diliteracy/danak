package org.danakapp.danak.core.database.entity

data class UserWithActivityEntity(
    val userFirstName: String,
    val userLastName: String,
    val persianListName: String,
    val uniqueListName: String,
    val totalUnits: Int,
    val completedUnits: Int
)
