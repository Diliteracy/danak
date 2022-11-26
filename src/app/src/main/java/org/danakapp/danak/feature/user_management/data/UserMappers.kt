package org.danakapp.danak.feature.user_management.data

import org.danakapp.danak.core.SessionDataUser
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.core.database.entity.UserWithActivenessEntity
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness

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

fun UserWithActivenessEntity.toUserWithActiveness() = UserWithActiveness(
    this.userEntity.toUser(),
    this.isActive
)