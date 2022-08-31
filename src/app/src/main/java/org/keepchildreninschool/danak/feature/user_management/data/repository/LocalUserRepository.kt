package org.keepchildreninschool.danak.feature.user_management.data.repository

import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
import org.keepchildreninschool.danak.core.database.dao.UserDAO
import org.keepchildreninschool.danak.core.database.entity.UserEntity
import org.keepchildreninschool.danak.core.database.entity.UserWithActivenessEntity
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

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

    override fun changeActiveUser(userId: Long) {
        unitExtraDataManager.currentUser = userId
    }

    override suspend fun isUserExist(firstName: String, lastName: String): Boolean {
        return userDAO.isUserExists(firstName, lastName) ?: false
    }

    override suspend fun updateUser(userId: Long, firstName: String, lastName: String) {
        val userEntity = UserEntity(userId, firstName, lastName)
        userDAO.updateUser(userEntity)
    }

    override suspend fun createUser(firstName: String, lastName: String) {
        val userEntity = UserEntity(firstName, lastName)
        val createdUserId = userDAO.createUser(userEntity)
        changeActiveUser(createdUserId!!)
    }
}