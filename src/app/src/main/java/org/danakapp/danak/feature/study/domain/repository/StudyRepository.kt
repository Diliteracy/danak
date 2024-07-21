package org.danakapp.danak.feature.study.domain.repository

import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.study.domain.model.DiagnosticsQuestion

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

    /**
     * Sets work day complete.
     *
     * @param userId
     * @param listId
     */
    suspend fun setStudyWorkDayComplete(userId: Long, listId: Long)

    /**
     * Returns the study unit index using given userId and listId
     *
     * @param userId
     * @param listId
     * @return study unit index
     */
    suspend fun getStudyUnitIndex(userId: Long, listId: Long): Int

    /**
     * Sets study unit index.
     *
     * @param userId
     * @param listId
     * @param index
     */
    suspend fun setStudyUnitIndex(userId: Long, listId: Long, index: Int)

    /**
     * Returns n number of units starting of an step (inclusive)
     *
     * @param listId id of the list which units will be retrieved from
     * @param startStep the starting step. the unit with startStep
     * will be included in the result list
     * @param unitCount number of units which will be in the result list
     * @return a list of units
     */
    suspend fun getStudyUnits(listId: Long, startStep: Int, unitCount: Int): List<UnitEntity>

    /**
     * Returns the last step the user completed in a given list.
     *
     * @param userId
     * @param listId
     * @return an int represent the last completed step
     */
    suspend fun getLastCompletedUnitStep(userId: Long, listId: Long): Int

    /**
     * Returns specific number of random star colors.
     *
     * @param starCount
     * @return a list of star color
     */
    suspend fun getRandomStarColors(starCount: Int): List<Int>

    /**
     * Returns id of an unit list entity.
     *
     * @param listId
     * @param step
     * @return The ID of the unit at the specified step in the list, or {@code null} if not found.
     */
    suspend fun getUnitListId(listId: Long, step: Int): Long?

    /**
     * Sets given unitList as completed for given user.
     *
     * @param userId The ID of the user.
     * @param unitListId The ID of the unit list.
     * @param timeSpent The time that user spent to complete the unit.
     */
    suspend fun setUserProgressInStudyUnits(userId: Long, unitListId: Long, timeSpent: Long)

    /**
     * Returns specific number of random level colors.
     *
     * @param levelCount
     * @return a list of level color
     */
    suspend fun getRandomLevelColors(levelCount: Int): List<Int>

    /**
     * Returns total level count of the given list.
     *
     * @param listId
     * @return The total count of levels in the specified list.
     */
    suspend fun getTotalLevelCount(listId: Long): Int

    /**
     * Returns true if user reached a new level.
     *
     * @param userId
     * @param listId
     * @return true if the user has reached a new level, false otherwise
     */
    suspend fun isNewLevelReached(userId: Long, listId: Long): Boolean

    /**
     * Returns current level of user in list.
     *
     * @param userId
     * @param listId
     * @return The current reached level of the user in the specified list.
     */
    suspend fun getCurrentReachedLevel(userId: Long, listId: Long): Int

    /**
     * Sets last reached level for given user in given list
     *
     * @param userId
     * @param listId
     */
    suspend fun setLastReachedLevel(userId: Long, listId: Long, level: Int)

    /**
     * Returns a list of unit indexes which reviewed.
     *
     * @param userId
     * @param listId
     * @return A list of integers representing the indexes of the reviewed units in the specified list.
     */
    suspend fun getReviewedUnitIndexes(userId: Long, listId: Long): List<Int>

    /**
     * Sets reviewed unit index.
     *
     * @param userId
     * @param listId
     * @param unitIndex
     */
    suspend fun setReviewedUnitIndex(userId: Long, listId: Long, unitIndex: Int)

    /**
     * Saves remedial units that are from given list for given user.
     *
     * @param userId The user id of the user that remedial units will be saved for.
     * @param listId The list id of the list that remedial units are from.
     * @param unitIds The remedial units' ids.
     */
    suspend fun saveRemedialUnits(userId: Long, listId: Long, unitIds: List<String>)

    /**
     * Saves diagnostics activity data  for given user.
     *
     * @param userId The user id.
     * @param unitListId The unit list id of the diagnostics unit.
     * @param totalQuestionsCount The total number of questions that asked from user.
     * @param wrongAnswersCount  The total number of wrong answers that user gave.
     * @param questions The data of all questions that asked.
     */
    suspend fun saveDiagnosticsActivity(
        userId: Long,
        unitListId: Long,
        totalQuestionsCount: Int,
        wrongAnswersCount: Int,
        questions: List<DiagnosticsQuestion>
    )
}