package org.danakapp.danak.feature.user_management.data.repository

import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.core.database.entity.UserWithActivenessEntity
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.user_management.data.data_source.RecoveryUserService
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.user_management.data.toUser
import org.danakapp.danak.feature.user_management.data.toUserWithActiveness
import org.danakapp.danak.feature.user_management.domain.model.Activity
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.model.UserWithActivity
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * The LocalUserRepository class is responsible for managing user data in a local database.
 */
class LocalUserRepository @Inject constructor(
    @Api private val recoveryUserService: RecoveryUserService,
    private val userDAO: UserDAO,
    private val userActivityDAO: UserActivityDAO,
    private val unitListDAO: UnitListDAO,
    private val listDAO: ListDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : UserRepository {
    override suspend fun getActiveUser(): User? {
        val activeUserId = unitExtraDataManager.currentUser
        if (activeUserId == -1L) {
            return null
        }
        return userDAO.getUser(activeUserId)?.toUser()
    }

    /**
     * This function is used to retrieve a list of UserWithActivenessEntity objects.
     *
     * @return A list of UserWithActivenessEntity objects.
     *
     */
    override suspend fun getNonArchivedUsers(): List<UserWithActiveness> {
        val userEntities = userDAO.getNonArchivedUsers()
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
        return userWithActivenessEntities.map { it.toUserWithActiveness() }
    }

    /**
     * Returns a user using its name.
     *
     * @param firstName The firstName of the user.
     * @param lastName The lastName of the user.
     * @return The user. null if there is not such a user in database.
     */
    override suspend fun getUserByName(firstName: String, lastName: String): User? {
        return userDAO.getUserName(firstName, lastName)?.toUser()
    }

    /**
     * Returns a user using its universal id.
     *
     * @param universalId The universal id of the user.
     * @return The user. null if there is not such a user in database.
     */
    override suspend fun getUserByUniversalId(universalId: Long): User? {
        return userDAO.getUserByUniversalId(universalId)?.toUser()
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

    /**
     * Recovers user data from server.
     *
     * @param recoveryPhrase The recovery phrase assigned to the user on server.
     * This is needed to fetch this specific user's data.
     * @param androidId The android id of this device.
     * @return User data with its activity.
     */
    override suspend fun recoverUserFromServer(
        recoveryPhrase: String,
        androidId: String
    ): UserWithActivity {
        val token = recoveryUserService.authenticate(
            CredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        ).token
        val recoveredUser =
            recoveryUserService.recoverUser("Bearer $token", androidId, recoveryPhrase)
        return UserWithActivity(
            user = User(
                id = -1,
                firstName = recoveredUser.userFirstName,
                lastName = recoveredUser.userLastName,
                universalId = recoveredUser.userUniversalId,
                isArchived = false
            ),
            activities = recoveredUser.activities.map {
                Activity(
                    listUniqueName = it.listUniqueName,
                    totalUnitsCount = it.totalUnitsCount,
                    completedUnitsCount = it.completedUnitsCount
                )
            }
        )
    }

    /**
     * Updates user's activity in app's database.
     *
     * @param userId The id of the user in database.
     * @param activities The activities of the user.
     */
    override suspend fun updateUserActivity(userId: Long, activities: List<Activity>) {
        activities.forEach { activity ->
            val listId = listDAO.getListIdByName(activity.listUniqueName)!!
            unitListDAO.getUnitList(
                listId = listId,
                step = activity.completedUnitsCount
            )?.let { unitList ->
                userActivityDAO.setUserActivity(
                    UserActivityEntity(
                        userId,
                        unitList.id,
                        System.currentTimeMillis(),
                        false,
                        true,
                        0
                    )
                )
            }
        }
    }

    /**
     * Sets given user's universal id.
     *
     * @param userId The user id that will be edited.
     * @param universalId The universal id that  will be set.
     */
    override suspend fun setUserUniversalId(userId: Long, universalId: Long) {
        val userEntity = userDAO.getUser(userId)!!
        userEntity.setUniversalId(universalId)
        userDAO.updateUser(userEntity)
    }
}