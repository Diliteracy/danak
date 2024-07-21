package org.danakapp.danak.feature.unit.data

import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.unit.domain.model.Unit

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.target,
    this.config,
    this.params,
    this.icon
)