package org.danakapp.danak.feature.user_management.data

import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.core.database.entity.UserWithActivenessEntity
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness

/**
 * This file contains extension functions that convert between different user-related entities and data models.
 *
 */
fun UserEntity.toUser() = User(
    id = this.id,
    firstName = this.firstName,
    lastName = this.lastName,
    universalId = this.universalId,
    isArchived = this.isArchived
)

/**
 * This extension function converts a UserWithActivenessEntity object to a UserWithActiveness object.
 *
 * @return The converted UserWithActiveness object.
 *
 */
fun UserWithActivenessEntity.toUserWithActiveness() = UserWithActiveness(
    this.userEntity.toUser(),
    this.isActive
)