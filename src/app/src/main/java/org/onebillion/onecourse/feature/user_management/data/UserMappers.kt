package org.onebillion.onecourse.feature.user_management.data

import org.keepchildreninschool.core.SessionDataUser
import org.keepchildreninschool.core.database.entity.UserEntity
import org.keepchildreninschool.core.database.entity.UserWithActivenessEntity
import org.onebillion.onecourse.feature.user_management.domain.model.User
import org.onebillion.onecourse.feature.user_management.domain.model.UserWithActiveness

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