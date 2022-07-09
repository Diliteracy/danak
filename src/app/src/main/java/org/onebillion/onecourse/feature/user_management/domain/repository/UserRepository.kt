package org.onebillion.onecourse.feature.user_management.domain.repository

import org.keepchildreninschool.core.database.entity.UserEntity


interface UserRepository {
    /**
     * Returns the active user.
     *
     * @return the active user
     */
    suspend fun getActiveUser(): UserEntity?
}