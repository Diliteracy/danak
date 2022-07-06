package org.onebillion.onecourse.feature.play_zone.domain.model

import org.keepchildreninschool.core.database.entity.UnitEntity

data class PlayZoneUnit(
    val id: String,
    val icon: String,
    val isLibrary: Boolean
)

fun UnitEntity.toPlayZoneUnit() = PlayZoneUnit(
    this.id,
    this.icon,
    this.target == "OC_Library"
)
