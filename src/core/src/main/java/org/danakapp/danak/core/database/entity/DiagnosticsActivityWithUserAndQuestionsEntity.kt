package org.danakapp.danak.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ActivityWithUserAndQuestionsEntity(
    @Embedded val diagnosticsActivity: DiagnosticsActivityEntity,
    @Relation(
        parentColumn = "userId",
        entityColumn = "id"
    )
    val user: UserEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "activityId"
    )
    val questions: List<DiagnosticsQuestionEntity>,
    @Relation(
        parentColumn = "unitListId",
        entityColumn = "id",
        entity = UnitListEntity::class
    )
    val unitAndList: UnitAndListEntity
)

data class UnitAndListEntity(
    @Embedded val unitList: UnitListEntity,
    @Relation(
        parentColumn = "unitId",
        entityColumn = "id"
    )
    val unit: UnitEntity,
    @Relation(
        parentColumn = "listId",
        entityColumn = "id"
    )
    val list: ListEntity
)