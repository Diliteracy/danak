package org.onebillion.onecourse.feature.list_management.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.database.ApplicationDatabase
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class LocalListRepository @Inject constructor(
    private val database: ApplicationDatabase,
    private val unitExtraDataManager: UnitExtraDataManager
) : ListRepository {
    override fun getActiveStudyList(userId: Long): Long {
        return unitExtraDataManager.getActiveStudyList(userId)
    }

    override suspend fun getPresenterName(listId: Long): String? {
        return database.listDAO().getListPresenterNameById(listId)
    }
}