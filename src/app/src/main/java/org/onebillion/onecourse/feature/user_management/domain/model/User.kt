package org.onebillion.onecourse.feature.user_management.domain.model

import org.keepchildreninschool.core.SessionDataUser
import org.keepchildreninschool.core.database.entity.UserEntity

data class User(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val avatar: String? = null
)

fun UserEntity.toUser() = User(
    this.id,
    this.firstName,
    this.lastName,
    null
)

fun User.toSessionDataUser() = SessionDataUser(
    this.id,
    this.firstName,
    this.lastName,
    this.avatar
)