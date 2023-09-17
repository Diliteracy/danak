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
     * @return A list of ListWithProgressEntity objects representing the study lists with progress status.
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
     * @return true if the active study list is completed, false otherwise.
     */
    suspend fun isActiveStudyListCompleted(userId: Long): Boolean

    /**
     * Resets work day completion status for given user in given list to default value (false).
     *
     * @param userId
     * @param listId
     */
    suspend fun resetWorkDayCompletionStatus(userId: Long, listId: Long)

    /**
     * Resets study unit index to default value (1).
     *
     * @param userId
     * @param listId
     */
    suspend fun resetStudyUnitIndex(userId: Long, listId: Long)

    /**
     * Resets level of given user in given list.
     *
     * @param userId
     * @param listId
     */
    suspend fun resetLevel(userId: Long, listId: Long)
}