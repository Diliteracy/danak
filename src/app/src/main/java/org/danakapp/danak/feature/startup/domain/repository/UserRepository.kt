package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.feature.startup.domain.model.User


interface UserRepository {
    /**
     * Returns the active user.
     *
     * @return the active user
     */
    suspend fun getActiveUser(): User?
}