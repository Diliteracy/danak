package org.onebillion.onecourse.feature.study.domain.repository

interface StudyRepository {
    /**
     * Checks and returns study work day status of an user.
     *
     * @param userId
     * @param listId
     * @return true if work day is complete false otherwise.
     */
    suspend fun isStudyWorkDayComplete(userId: Long, listId: Long): Boolean
}