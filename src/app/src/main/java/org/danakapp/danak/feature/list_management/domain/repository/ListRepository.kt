package org.danakapp.danak.feature.list_management.domain.repository

import org.danakapp.danak.core.database.entity.ListEntity
import org.danakapp.danak.core.database.entity.ListWithProgressEntity

interface ListRepository {
    /**
     * Returns the active study list of the given user id.
     *
     * @param userId
     * @return active study list
     */
    suspend fun getActiveStudyList(userId: Long): ListEntity?

    /**
     * Changes active study list of given user with given list id.
     *
     * @param userId
     * @param listId
     */
    suspend fun setActiveStudyList(userId: Long, listId: Long)

    /**
     * Returns all study lists with user progress in them.
     *
     * @param userId
     * @return
     */
    suspend fun getStudyListsWithUserProgressStatus(userId: Long): List<ListWithProgressEntity>

    /**
     * Removes user progress in given list.
     *
     * @param userId
     * @param listId
     */
    suspend fun removeUserProgress(userId: Long, listId: Long)

    /**
     * Returns true if active list for given user is completed.
     *
     * @return
     */
    suspend fun isActiveStudyListCompleted(userId: Long): Boolean
}