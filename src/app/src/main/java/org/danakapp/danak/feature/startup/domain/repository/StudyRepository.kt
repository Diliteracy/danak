package org.danakapp.danak.feature.startup.domain.repository

interface StudyRepository {
    /**
     * Checks and returns study work day status of an user.
     *
     * @param userId
     * @param listId
     * @return true if work day is complete false otherwise.
     */
    suspend fun isStudyWorkDayComplete(userId: Long, listId: Long): Boolean

    /**
     * Checks and returns whatever study work day has changed or not from last session.
     *
     * @param userId
     * @param listId
     * @return true if work day has changed false otherwise.
     */
    suspend fun isStudyWorkDayChanged(userId: Long, listId: Long): Boolean

    /**
     * Resets study work day for an user. This changes work day and resets indexes.
     *
     * @param userId
     * @param listId
     */
    suspend fun resetStudyWorkDay(userId: Long, listId: Long)
}