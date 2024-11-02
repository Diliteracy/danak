package org.danakapp.danak.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class UnitWithUnitListEntity(
    @Embedded val unitList: UnitListEntity,
    @Relation(
        parentColumn = "unitId",
        entityColumn = "id"
    )
    val unit: UnitEntity
)