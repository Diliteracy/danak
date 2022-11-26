package org.danakapp.danak.feature.library.domain.model

import org.danakapp.danak.core.database.entity.UnitEntity

data class Unit(
    val id: String,
    val icon: String
)

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.icon
)
