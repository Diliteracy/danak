package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.core.database.entity.ListEntity

interface UnitListRepository {
    /**
     * Checks if database should be updated with units and lists in assets.
     *
     * @return true if database should be updated false otherwise.
     */
    fun shouldUpdateListsAndUnitsInDatabase(): Boolean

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
     * Returns true if active list for given user is completed.
     *
     * @return true if the active study list is completed, false otherwise.
     */
    suspend fun isActiveStudyListCompleted(userId: Long): Boolean
}