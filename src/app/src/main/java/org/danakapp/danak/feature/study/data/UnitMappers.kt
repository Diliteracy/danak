package org.danakapp.danak.feature.study.data

import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.study.domain.model.Unit

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.icon
)