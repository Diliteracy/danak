package org.onebillion.onecourse.feature.study.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.database.dao.UnitListDAO
import org.keepchildreninschool.core.database.dao.UserActivityDAO
import org.keepchildreninschool.core.database.entity.UserActivityEntity
import org.keepchildreninschool.core.date.DayHelper
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import org.onebillion.utils.ConfigManager
import org.onebillion.utils.OBUtils
import javax.inject.Inject

class LocalStudyRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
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
        userActivityDAO.getLastUserActivityStepInList(userId, listId).toInt()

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
}