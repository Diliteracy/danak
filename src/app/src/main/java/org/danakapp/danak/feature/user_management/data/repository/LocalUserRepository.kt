package org.danakapp.danak.feature.user_management.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.core.database.entity.UserWithActivenessEntity
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * The LocalUserRepository class is responsible for managing user data in a local database.
 *
 */
class LocalUserRepository @Inject constructor(
    private val userDAO: UserDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : UserRepository {
    override suspend fun getActiveUser(): UserEntity? {
        val activeUserId = unitExtraDataManager.currentUser
        if (activeUserId == -1L) {
            return null
        }
        return userDAO.getUser(activeUserId)
    }

    /**
     * This function is used to retrieve a list of UserWithActivenessEntity objects.
     *
     * @return A list of UserWithActivenessEntity objects.
     *
     */
    override suspend fun getUsers(): List<UserWithActivenessEntity> {
        val userEntities = userDAO.getUsers()
        val activeUserId: Long = unitExtraDataManager.currentUser
        val userWithActivenessEntities: MutableList<UserWithActivenessEntity> = ArrayList()
        userEntities?.let {
            for (userEntity in userEntities) {
                userEntity?.let {
                    val user = UserWithActivenessEntity(
                        userEntity,
                        userEntity.getId() == activeUserId
                    )
                    userWithActivenessEntities.add(user)
                }
            }
        }
        return userWithActivenessEntities
    }

    /**
     * This function is used to change the active user.
     *
     * @param userId The ID of the user to set as active.
     */
    override fun changeActiveUser(userId: Long) {
        unitExtraDataManager.currentUser = userId
    }

    /**
     * This function is used to check if a user with the given first name and last name exists.
     *
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @return True if the user exists, false otherwise.
     */
    override suspend fun isUserExist(firstName: String, lastName: String): Boolean {
        return userDAO.isUserExists(firstName, lastName) ?: false
    }

    /**
     * This function is used to update a user's information.
     *
     * @param userId The ID of the user to update.
     * @param firstName The new first name of the user.
     * @param lastName The new last name of the user.
     *
     */
    override suspend fun updateUser(userId: Long, firstName: String, lastName: String) {
        val userEntity = userDAO.getUser(userId)
        userEntity?.let {
            it.firstName = firstName
            it.lastName = lastName
            userDAO.updateUser(it)
        }
    }

    /**
     * This function is used to create a new user.
     *
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @return The id of created user.
     */
    override suspend fun createUser(firstName: String, lastName: String): Long {
        val userEntity = UserEntity(firstName, lastName)
        return userDAO.createUser(userEntity)!!
    }
}