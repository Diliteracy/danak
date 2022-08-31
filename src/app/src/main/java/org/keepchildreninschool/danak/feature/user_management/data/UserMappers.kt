package org.keepchildreninschool.danak.feature.user_management.data

import org.keepchildreninschool.danak.core.SessionDataUser
import org.keepchildreninschool.danak.core.database.entity.UserEntity
import org.keepchildreninschool.danak.core.database.entity.UserWithActivenessEntity
import org.keepchildreninschool.danak.feature.user_management.domain.model.User
import org.keepchildreninschool.danak.feature.user_management.domain.model.UserWithActiveness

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