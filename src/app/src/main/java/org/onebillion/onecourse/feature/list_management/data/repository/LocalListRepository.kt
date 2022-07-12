package org.onebillion.onecourse.feature.list_management.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.database.dao.ListDAO
import org.keepchildreninschool.core.database.dao.UserActivityDAO
import org.keepchildreninschool.core.database.entity.ListEntity
import org.keepchildreninschool.core.database.entity.ListWithProgressEntity
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class LocalListRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val userActivityDAO: UserActivityDAO,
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
}