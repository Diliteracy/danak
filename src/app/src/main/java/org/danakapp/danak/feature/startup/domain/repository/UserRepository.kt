package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.core.database.entity.UserEntity


interface UserRepository {
    /**
     * Returns the active user.
     *
     * @return the active user
     */
    suspend fun getActiveUser(): UserEntity?
}