package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.time.DayHelper
import org.danakapp.danak.feature.startup.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class represents a local study repository.
 * It is responsible for handling operations related to study data in a local database.
 */
class LocalStudyRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : StudyRepository {

    /**
     * This function is used to check if a study's work day is complete for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return {@code true} if the work day is complete, {@code false} otherwise.
     */
    override suspend fun isStudyWorkDayComplete(userId: Long, listId: Long) =
        unitExtraDataManager.isWorkDayCompleted(userId, listId)

    /**
     * This function is used to check if the work day for a study has changed for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return {@code true} if the work day has changed, {@code false} otherwise.
     */
    override suspend fun isStudyWorkDayChanged(userId: Long, listId: Long) =
        DayHelper.getCurrentDay() != unitExtraDataManager.getLastWorkDay(userId, listId)

    /**
     * This function is used to reset the study work day for a specific user and list.
     * It performs the following operations:
     * 1. Resets the completed grid menu unit indexes for the user and list.
     * 2. Sets the current study unit index to 1 for the user and list.
     * 3. Marks the work day as not completed for the user and list.
     * 4. Sets the last work day to the current day for the user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     *
     */
    override suspend fun resetStudyWorkDay(userId: Long, listId: Long) {
        unitExtraDataManager.resetCompletedGridMenuUnitIndexes(userId, listId)
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, 1)
        unitExtraDataManager.setWorkDayCompleted(userId, listId, false)
        unitExtraDataManager.setLastWorkDay(userId, listId, DayHelper.getCurrentDay())
    }
}