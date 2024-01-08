package org.danakapp.danak.feature.startup.data

import org.danakapp.danak.core.SessionDataUser
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.feature.startup.domain.model.User

/**
 * This file contains extension functions that convert between different user-related entities and data models.
 *
 */
fun UserEntity.toUser() = User(
    this.id,
    this.firstName,
    this.lastName,
    null
)

/**
 * This extension function converts a User object to a SessionDataUser object.
 *
 * @return The converted SessionDataUser object.
 *
 */
fun User.toSessionDataUser() = SessionDataUser(
    this.id,
    this.firstName,
    this.lastName,
    this.avatar
)