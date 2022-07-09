package org.onebillion.onecourse.feature.list_management.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.database.dao.ListDAO
import org.keepchildreninschool.core.database.entity.ListEntity
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class LocalListRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : ListRepository {
    override suspend fun getActiveStudyList(userId: Long): ListEntity? {
        return listDAO.getListById(unitExtraDataManager.getActiveStudyList(userId))
    }
}