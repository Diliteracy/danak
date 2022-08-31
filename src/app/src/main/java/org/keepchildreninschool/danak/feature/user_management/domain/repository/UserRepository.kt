package org.keepchildreninschool.danak.feature.user_management.domain.repository

import org.keepchildreninschool.danak.core.database.entity.UserEntity
import org.keepchildreninschool.danak.core.database.entity.UserWithActivenessEntity


interface UserRepository {
    /**
     * Returns the active user.
     *
     * @return the active user
     */
    suspend fun getActiveUser(): UserEntity?

    /**
     * Returns all users.
     *
     * @return
     */
    suspend fun getUsers(): List<UserWithActivenessEntity>

    /**
     * Changes active user.
     *
     * @param userId
     */
    fun changeActiveUser(userId: Long)

    /**
     * Returns true if a user already exist.
     *
     * @param firstName
     * @param lastName
     * @return
     */
    suspend fun isUserExist(firstName: String, lastName: String): Boolean

    /**
     * Updates a user with given values.
     *
     * @param userId
     * @param firstName
     * @param lastName
     */
    suspend fun updateUser(userId: Long, firstName: String, lastName: String)

    /**
     * Creates a user with given values.
     *
     * @param firstName
     * @param lastName
     */
    suspend fun createUser(firstName: String, lastName: String)
}