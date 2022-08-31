package org.keepchildreninschool.danak.core.database.entity

import androidx.room.Embedded

data class ListWithProgressEntity(
    @Embedded val listEntity: ListEntity,
    val totalUnits: Int,
    val completedUnits: Int
)
