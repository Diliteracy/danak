package org.danakapp.danak.feature.list_management.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.ListEntity
import org.danakapp.danak.core.database.entity.ListWithProgressEntity
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class LocalListRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val unitListDAO: UnitListDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : ListRepository {
    override suspend fun getActiveStudyList(userId: Long): ListEntity? {
        return listDAO.getListById(unitExtraDataManager.getActiveStudyList(userId))
    }

    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
    }

    override suspend fun getStudyListsWithUserProgressStatus(userId: Long): List<ListWithProgressEntity> {
        return userActivityDAO.getStudyListsWithUserProgress(userId)
    }

    override suspend fun removeUserProgress(userId: Long, listId: Long) {
        userActivityDAO.clearUserActivity(userId, listId)
    }

    override suspend fun isActiveStudyListCompleted(userId: Long): Boolean {
        val activeList = listDAO.getListById(unitExtraDataManager.getActiveStudyList(userId))
            ?: return true
        val totalUnits = unitListDAO.getUnitCountByListId(activeList.id)
        val completedUnits = userActivityDAO
            .getLastUserActivityStepInList(userId, activeList.id)?.toInt() ?: 0
        return completedUnits >= totalUnits
    }

    override suspend fun resetWorkDayCompletionStatus(
        userId: Long,
        listId: Long
    ) {
        unitExtraDataManager.setWorkDayCompleted(userId, listId, false)
    }

    override suspend fun resetStudyUnitIndex(userId: Long, listId: Long) =
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, 1)

    override suspend fun resetLevel(userId: Long, listId: Long) =
        unitExtraDataManager.setLastReachedLevel(userId, listId, 0)
}