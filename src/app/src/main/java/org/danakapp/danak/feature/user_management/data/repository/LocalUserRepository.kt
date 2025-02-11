package org.danakapp.danak.feature.user_management.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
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
        val activeUserId = unitExtraDataManager.getCurrentUser()
        if (activeUserId == -1L) {
            return null
        }
        return userDAO.getUser(activeUserId)?.toUser()
    }

    override suspend fun getNonArchivedUsers(): Flow<List<UserWithActiveness>> {
        return unitExtraDataManager.getCurrentUserAsFlow()
            .combine(userDAO.getNonArchivedUsers()) { activeUserId, users ->
                val userWithActivenessEntities: MutableList<UserWithActivenessEntity> = ArrayList()
                for (userEntity in users) {
                    val user = UserWithActivenessEntity(
                        userEntity,
                        userEntity.getId() == activeUserId
                    )
                    userWithActivenessEntities.add(user)
                }
                userWithActivenessEntities.map { it.toUserWithActiveness() }
            }
    }

    override suspend fun getUserByName(firstName: String, lastName: String): User? {
        return userDAO.getUserName(firstName, lastName)?.toUser()
    }

    override suspend fun getUserById(id: Long): User? {
        return userDAO.getUser(id)?.toUser()
    }

    override suspend fun getUserByUniversalId(universalId: Long): User? {
        return userDAO.getUserByUniversalId(universalId)?.toUser()
    }

    override fun changeActiveUser(userId: Long) {
        unitExtraDataManager.setCurrentUser(userId)
    }

    override suspend fun isUserExist(firstName: String, lastName: String): Boolean {
        return userDAO.isUserExists(firstName, lastName) ?: false
    }

    override suspend fun updateUser(userId: Long, firstName: String, lastName: String) {
        val userEntity = userDAO.getUser(userId)
        userEntity?.let {
            it.firstName = firstName
            it.lastName = lastName
            userDAO.updateUser(it)
        }
    }

    override suspend fun createUser(firstName: String, lastName: String): Long {
        val userEntity = UserEntity(firstName, lastName)
        return userDAO.createUser(userEntity)!!
    }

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

    override suspend fun setUserUniversalId(userId: Long, universalId: Long) {
        val userEntity = userDAO.getUser(userId)!!
        userEntity.setUniversalId(universalId)
        userDAO.updateUser(userEntity)
    }
}