package org.danakapp.danak.feature.explore.domain.model

import org.danakapp.danak.core.database.entity.UnitEntity

data class Unit(
    val id: String,
    var icon: String
)

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.icon
)
