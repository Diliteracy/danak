package org.onebillion.onecourse.feature.explore.domain.model

import org.keepchildreninschool.core.database.entity.UnitEntity

data class Unit(
    val id: String,
    var icon: String
)

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.icon
)
