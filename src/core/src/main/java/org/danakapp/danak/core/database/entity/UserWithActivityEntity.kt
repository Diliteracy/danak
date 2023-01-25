package org.danakapp.danak.core.database.entity

data class UserWithActivityEntity(
    val userFirstName: String,
    val userLastName: String,
    val listName: String,
    val totalUnits: Int,
    val completedUnits: Int
)
