package org.danakapp.danak.feature.user_management.domain.repository

import kotlinx.coroutines.flow.Flow
import org.danakapp.danak.feature.user_management.domain.model.Activity
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.model.UserWithActivity


interface UserRepository {
    /**
     * Returns the active user.
     *
     * @return the active user
     */
    suspend fun getActiveUser(): User?

    /**
     * Returns all non archived users and indicates which one is active.
     *
     * @return A flow of list of UserWithActivenessEntity objects representing
     * the non archived users with their activeness status.
     */
    suspend fun getNonArchivedUsers(): Flow<List<UserWithActiveness>>

    /**
     * Returns a user using its name.
     *
     * @param firstName The firstName of the user.
     * @param lastName The lastName of the user.
     * @return The user. null if there is not such a user in database.
     */
    suspend fun getUserByName(firstName: String, lastName: String): User?

    /**
     * Returns a user using its id.
     *
     * @param id The id of the user.
     * @return The user. null if there is not such a user in database.
     */
    suspend fun getUserById(id: Long): User?

    /**
     * Returns a user using its universal id.
     *
     * @param universalId The universal id of the user.
     * @return The user. null if there is not such a user in database.
     */
    suspend fun getUserByUniversalId(universalId: Long): User?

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
     * @return  true if a user with the given first name and last name exists, false otherwise.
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
     * @return id of created user
     */
    suspend fun createUser(firstName: String, lastName: String): Long

    /**
     * Recovers user data from server.
     *
     * @param recoveryPhrase The recovery phrase assigned to the user on server.
     * This is needed to fetch this specific user's data.
     * @param androidId The android id of this device.
     * @return User data with its activity.
     */
    suspend fun recoverUserFromServer(recoveryPhrase: String, androidId: String): UserWithActivity

    /**
     * Updates user's activity in app's database.
     *
     * @param userId The id of the user in database.
     * @param activities The activities of the user.
     */
    suspend fun updateUserActivity(userId: Long, activities: List<Activity>)

    /**
     * Sets given user's universal id.
     *
     * @param userId The user id that will be edited.
     * @param universalId The universal id that  will be set.
     */
    suspend fun setUserUniversalId(userId: Long, universalId: Long)
}