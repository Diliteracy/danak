package org.danakapp.danak.feature.settings.domain.model

import org.danakapp.danak.core.database.entity.UnitEntity

data class Unit(
    val id: String,
    val target: String,
    val config: String,
    val params: String,
    val icon: String
)

fun UnitEntity.toUnit() = Unit(
    this.id,
    this.target,
    this.config,
    this.params,
    this.icon
)
