package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.feature.startup.domain.repository.UserRepository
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
}