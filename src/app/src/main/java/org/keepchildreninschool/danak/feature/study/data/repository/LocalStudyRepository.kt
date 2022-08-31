package org.keepchildreninschool.danak.feature.study.data.repository

import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
import org.keepchildreninschool.danak.core.database.dao.ListDAO
import org.keepchildreninschool.danak.core.database.dao.UnitListDAO
import org.keepchildreninschool.danak.core.database.dao.UserActivityDAO
import org.keepchildreninschool.danak.core.database.entity.UserActivityEntity
import org.keepchildreninschool.danak.core.date.DayHelper
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import javax.inject.Inject

class LocalStudyRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val listDAO: ListDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : StudyRepository {
    override suspend fun isStudyWorkDayComplete(userId: Long, listId: Long) =
        unitExtraDataManager.isWorkDayCompleted(userId, listId)

    override suspend fun isStudyWorkDayChanged(userId: Long, listId: Long) =
        DayHelper.getCurrentDay() > unitExtraDataManager.getLastWorkDay(userId, listId)

    override suspend fun resetStudyWorkDay(userId: Long, listId: Long) {
        unitExtraDataManager.resetCompletedGridMenuUnitIndexes(userId, listId)
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, 1)
        unitExtraDataManager.setWorkDayCompleted(userId, listId, false)
        unitExtraDataManager.setLastWorkDay(userId, listId, DayHelper.getCurrentDay())
    }

    override suspend fun setStudyWorkDayComplete(userId: Long, listId: Long) =
        unitExtraDataManager.setWorkDayCompleted(userId, listId, true)

    override suspend fun getStudyUnitIndex(userId: Long, listId: Long) =
        unitExtraDataManager.getCurrentStudyUnitIndex(userId, listId)

    override suspend fun setStudyUnitIndex(userId: Long, listId: Long, index: Int) =
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, index)

    override suspend fun getStudyUnits(
        listId: Long,
        startStep: Int,
        unitCount: Int
    ) = unitListDAO.getStudyUnits(listId, startStep, unitCount)

    override suspend fun getLastCompletedUnitStep(userId: Long, listId: Long) =
        userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0

    override suspend fun getRandomStarColors(starCount: Int): List<Int> {
        val starColors = arrayListOf<Int>()
        ConfigManager.getInstance().starColors.shuffle()
        for (colorString in ConfigManager.getInstance().starColors.subList(0, starCount)) {
            starColors.add(OBUtils.getInstance().colorFromRGBString(colorString))
        }
        return starColors
    }

    override suspend fun getUnitListId(listId: Long, step: Int): Long? {
        return unitListDAO.getUnitList(listId, step.toLong())?.id
    }

    override suspend fun setUserProgressInStudyUnits(userId: Long, unitListId: Long) {
        userActivityDAO.setUserActivity(
            UserActivityEntity(
                userId,
                unitListId,
                System.currentTimeMillis(),
                false
            )
        )
    }

    override suspend fun getRandomLevelColors(levelCount: Int): List<Int> {
        val levelColors = arrayListOf<Int>()
        ConfigManager.getInstance().rectColors.shuffle()
        for (colorString in ConfigManager.getInstance().rectColors.subList(0, levelCount)) {
            levelColors.add(OBUtils.getInstance().colorFromRGBString(colorString))
        }
        return levelColors
    }

    override suspend fun getTotalLevelCount(listId: Long): Int {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val totalUnitsCount = unitListDAO.getUnitCountByListId(listId).toInt()
        return totalUnitsCount / (sessionUnitCount * 7)
    }

    override suspend fun isNewLevelReached(userId: Long, listId: Long): Boolean {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val lastCompletedStep =
            userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        val currentReachedLevel = lastCompletedStep / (sessionUnitCount * 7)
        val lastReachedLevel = unitExtraDataManager.getLastReachedLevel(userId, listId)
        return currentReachedLevel > lastReachedLevel
    }

    override suspend fun getCurrentReachedLevel(userId: Long, listId: Long): Int {
        val sessionUnitCount = listDAO.getListById(listId)!!.sessionUnitCount
        val lastCompletedStep =
            userActivityDAO.getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        return lastCompletedStep / (sessionUnitCount * 7)
    }

    override suspend fun setLastReachedLevel(userId: Long, listId: Long, level: Int) =
        unitExtraDataManager.setLastReachedLevel(userId, listId, level)

    override suspend fun getReviewedUnitIndexes(userId: Long, listId: Long): List<Int> =
        unitExtraDataManager.getCompletedGridMenuUnitIndexes(userId, listId)

    override suspend fun setReviewedUnitIndex(userId: Long, listId: Long, unitIndex: Int) =
        unitExtraDataManager.addCompletedGridMenuUnitIndex(unitIndex, userId, listId)
}