package org.keepchildreninschool.danak.feature.list_management.domain.model

import org.keepchildreninschool.danak.core.SessionDataList
import org.keepchildreninschool.danak.core.database.entity.ListEntity

data class List(
    val id: Long,
    val name: String,
    val persianName: String,
    val presenterName: String,
    val token: Int,
    val unitCountPerSession: Int
)

fun ListEntity.toList() = List(
    this.id,
    this.name,
    this.persianName,
    this.presenterName,
    this.token.toInt(),
    this.sessionUnitCount
)

fun List.toSessionDataList() = SessionDataList(
    this.id,
    this.persianName,
    this.presenterName,
    this.unitCountPerSession
)
