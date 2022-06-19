package org.onebillion.onecourse.feature.list_management.domain.repository

import org.keepchildreninschool.core.database.entity.ListEntity

interface ListRepository {
    /**
     * Returns the active study list of the given user id.
     *
     * @param userId
     * @return active study list
     */
    suspend fun getActiveStudyList(userId: Long): ListEntity?
}