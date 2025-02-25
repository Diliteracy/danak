package org.danakapp.danak.feature.study.data.repository

import io.tempo.Tempo
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.DiagnosticsActivityDAO
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.RemedialUnitDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.DiagnosticsActivityEntity
import org.danakapp.danak.core.database.entity.DiagnosticsQuestionEntity
import org.danakapp.danak.core.database.entity.DiagnosticsQuestionResultEntity
import org.danakapp.danak.core.database.entity.RemedialUnitEntity
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.core.time.DayHelper
import org.danakapp.danak.feature.study.domain.model.DiagnosticsQuestion
import org.danakapp.danak.feature.study.domain.model.Unit
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import javax.inject.Inject

/**
 * This class represents a local study repository.
 * It is responsible for handling operations related to study data in a local database.
 */
class LocalStudyRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val listDAO: ListDAO,
    private val remedialUnitDAO: RemedialUnitDAO,
    private val diagnosticsActivityDAO: DiagnosticsActivityDAO,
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

    /**
     * This function is used to set the study work day as complete for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     *
     */
    override suspend fun setStudyWorkDayComplete(userId: Long, listId: Long) =
        unitExtraDataManager.setWorkDayCompleted(userId, listId, true)

    /**
     * This function is used to retrieve the current study unit index for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return The current study unit index.
     */
    override suspend fun getStudyUnitIndex(userId: Long, listId: Long) =
        unitExtraDataManager.getCurrentStudyUnitIndex(userId, listId)

    /**
     * This function is used to set the study unit index for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @param index The study unit index to be set.
     *
     */
    override suspend fun setStudyUnitIndex(userId: Long, listId: Long, index: Int) =
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, index)

    /**
     * This function is used to retrieve a list of study units for a specific list, starting from a given step and with a specified count.
     *
     * @param listId The ID of the list.
     * @param startStep The starting step of the study units to retrieve.
     * @param unitCount The number of study units to retrieve.
     * @return A list of study units.
     */
    override suspend fun getStudyUnits(
        listId: Long,
        startStep: Int,
        unitCount: Int
    ): List<Unit> {
        return unitListDAO.getUnitsWithUnitList(listId, startStep, unitCount).map {
            Unit(
                id = it.unit.id,
                icon = it.unit.icon,
                stepInList = it.unitList.step.toInt()
            )
        }
    }

    /**
     * This function is used to retrieve the last completed unit step for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return The last completed unit step, or 0 if no step has been completed.
     */
    override suspend fun getLastCompletedUnitStep(userId: Long, listId: Long) =
        userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0


    /**
     * This function is used to retrieve a list of random star colors.
     *
     * @param starCount The number of star colors to retrieve.
     * @return A list of star colors represented as integers.
     *
     */
    override suspend fun getRandomStarColors(starCount: Int): List<Int> {
        val starColors = arrayListOf<Int>()
        ConfigManager.getInstance().starColors.shuffle()
        for (colorString in ConfigManager.getInstance().starColors.subList(0, starCount)) {
            starColors.add(OBUtils.colorFromRGBString(colorString))
        }
        return starColors
    }

    /**
     * This function is used to retrieve the unit list ID for a specific list and step.
     *
     * @param listId The ID of the list.
     * @param step The step of the unit list.
     * @return The unit list ID if found, or null if not found.
     */
    override suspend fun getUnitListId(listId: Long, step: Int): Long? {
        return unitListDAO.getUnitList(listId, step.toLong())?.id
    }

    /**
     * This function is used to set the user's progress in study units by creating a user activity entry.
     *
     * @param userId The ID of the user.
     * @param unitListId The ID of the unit list.
     * @param timeSpent The time that user spent to complete the unit.
     */
    override suspend fun setUserProgressInStudyUnits(userId: Long, unitListId: Long, timeSpent: Long) {
        val correctTime = Tempo.nowOrNull()
        userActivityDAO.setUserActivity(
            UserActivityEntity(
                userId,
                unitListId,
                correctTime ?: System.currentTimeMillis(),
                correctTime != null,
                false,
                timeSpent
            )
        )
    }

    /**
     * This function is used to retrieve a list of random level colors.
     *
     * @param levelCount The number of level colors to retrieve.
     * @return A list of level colors represented as integers.
     *
     */
    override suspend fun getRandomLevelColors(levelCount: Int): List<Int> {
        return (1..levelCount).map {
            OBUtils
                .colorFromRGBString(ConfigManager.getInstance().rectColors.random())
        }
    }

    /**
     * This function is used to retrieve the total level count for a given list ID.
     *
     * @param listId The ID of the list.
     * @return The total level count.
     *
     */
    override suspend fun getTotalLevelCount(listId: Long): Int {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val totalUnitsCount = unitListDAO.getUnitCountByListId(listId).toInt()
        return totalUnitsCount / (sessionUnitCount * 7)
    }

    /**
     * This function is used to check if a new level has been reached for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return True if a new level has been reached, false otherwise.
     *
     */
    override suspend fun isNewLevelReached(userId: Long, listId: Long): Boolean {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val lastCompletedStep =
            userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        val currentReachedLevel = lastCompletedStep / (sessionUnitCount * 7)
        val lastReachedLevel = unitExtraDataManager.getLastReachedLevel(userId, listId)
        return currentReachedLevel > lastReachedLevel
    }

    /**
     * This function is used to retrieve the current reached level for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return The current reached level as an integer.
     */
    override suspend fun getCurrentReachedLevel(userId: Long, listId: Long): Int {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val lastCompletedStep =
            userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        return lastCompletedStep / (sessionUnitCount * 7)
    }

    /**
     * This function is used to set the last reached level for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @param level The level to be set as the last reached level.
     *
     */
    override suspend fun setLastReachedLevel(userId: Long, listId: Long, level: Int) =
        unitExtraDataManager.setLastReachedLevel(userId, listId, level)

    /**
     * This function is used to retrieve the reviewed unit indexes for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return A list of reviewed unit indexes.
     *
     */
    override suspend fun getReviewedUnitIndexes(userId: Long, listId: Long): List<Int> =
        unitExtraDataManager.getCompletedGridMenuUnitIndexes(userId, listId)

    /**
     * This function is used to set the reviewed unit index for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @param unitIndex The unit index to be set as reviewed.
     *
     */
    override suspend fun setReviewedUnitIndex(userId: Long, listId: Long, unitIndex: Int) =
        unitExtraDataManager.addCompletedGridMenuUnitIndex(unitIndex, userId, listId)

    /**
     * Saves remedial units that are from given list for given user.
     *
     * @param userId The user id of the user that remedial units will be saved for.
     * @param listId The list id of the list that remedial units are from.
     * @param unitIds The remedial units' ids.
     */
    override suspend fun saveRemedialUnits(userId: Long, listId: Long, unitIds: List<String>) {
        remedialUnitDAO.insertRemedialUnits(
            unitIds.map { unitId ->
                RemedialUnitEntity(
                    userId,
                    listId,
                    unitId,
                    null
                )
            }
        )
    }

    /**
     * Saves diagnostics activity data  for given user.
     *
     * @param userId The user id.
     * @param unitListId The unit list id of the diagnostics unit.
     * @param totalQuestionsCount The total number of questions that asked from user.
     * @param wrongAnswersCount  The total number of wrong answers that user gave.
     * @param questions The data of all questions that asked.
     */
    override suspend fun saveDiagnosticsActivity(
        userId: Long,
        unitListId: Long,
        totalQuestionsCount: Int,
        wrongAnswersCount: Int,
        questions: List<DiagnosticsQuestion>) {
        val correctTime = Tempo.nowOrNull()

        val activityId = diagnosticsActivityDAO.insertDiagnosticsActivity(
            DiagnosticsActivityEntity(
                userId,
                unitListId,
                totalQuestionsCount,
                wrongAnswersCount,
                correctTime ?: System.currentTimeMillis(),
                correctTime != null
            )
        )
        diagnosticsActivityDAO.insertDiagnosticsQuestions(questions.map {
            DiagnosticsQuestionEntity(
                activityId,
                it.eventId,
                it.parameters.joinToString("|"),
                it.correctAnswers.joinToString("|"),
                DiagnosticsQuestionResultEntity.valueOf(it.result.name)
            )
        })
    }
}