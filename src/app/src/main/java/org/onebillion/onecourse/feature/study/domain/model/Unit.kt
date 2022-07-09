package org.onebillion.onecourse.feature.study.domain.model

import org.keepchildreninschool.core.database.entity.UnitEntity

data class Unit(
    val id: String,
    val icon: String
)

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.icon
)
