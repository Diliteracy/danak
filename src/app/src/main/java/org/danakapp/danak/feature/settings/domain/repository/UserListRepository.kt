package org.danakapp.danak.feature.settings.domain.repository

import org.danakapp.danak.feature.settings.domain.model.ListProgress

interface UserListRepository {
    /**
     * Returns units count of given list.
     *
     * @param listId
     * @return The number of units in the specified list.
     */
    suspend fun getUnitsCount(listId: Long): Int

    /**
     * Removes user progress in given list.
     *
     * @param userId
     * @param listId
     */
    suspend fun clearUserProgress(userId: Long, listId: Long)

    /**
     * Sets progress of user in list.
     *
     * @param userId
     * @param listId
     * @param progress
     */
    suspend fun setUserProgress(userId: Long, listId: Long, progress: Int)

    /**
     * Returns progress of user in list.
     *
     * @param userId
     * @param listId
     * @return
     */
    suspend fun getUserProgress(userId: Long, listId: Long): ListProgress

    /**
     * Reports progress of all users on this device in each list.
     *
     * @param deviceId
     */
    suspend fun reportUsersProgress(deviceId: String)

    /**
     * Changes active study list of given user with given list id.
     *
     * @param userId
     * @param listId
     */
    suspend fun setActiveStudyList(userId: Long, listId: Long)
}