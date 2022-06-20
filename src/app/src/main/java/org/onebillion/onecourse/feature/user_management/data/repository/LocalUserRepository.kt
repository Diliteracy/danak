package org.onebillion.onecourse.feature.user_management.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.database.dao.UserDAO
import org.keepchildreninschool.core.database.entity.UserEntity
import org.onebillion.onecourse.feature.user_management.domain.repository.UserRepository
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
}