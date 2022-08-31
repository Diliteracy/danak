package org.keepchildreninschool.danak.feature.list_management.domain.model

import org.keepchildreninschool.danak.core.database.entity.ListWithProgressEntity

data class ListWithUserProgress(
    val id: Long,
    val persianName: String,
    val totalUnits: Int,
    val completedUnitsCount: Int,
    val isActive: Boolean = false,
    val listCompletionPercentage: Float = completedUnitsCount * 100f / totalUnits,
    val isListCompleted: Boolean = completedUnitsCount == totalUnits
)

fun ListWithProgressEntity.toListWithUserProgress() = ListWithUserProgress(
    id = this.listEntity.id,
    persianName = this.listEntity.persianName,
    totalUnits = this.totalUnits,
    completedUnitsCount = this.completedUnits
)
