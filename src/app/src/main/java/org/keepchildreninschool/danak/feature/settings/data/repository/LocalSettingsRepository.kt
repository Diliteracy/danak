package org.keepchildreninschool.danak.feature.settings.data.repository

import org.keepchildreninschool.danak.core.database.dao.UnitListDAO
import org.keepchildreninschool.danak.core.database.dao.UserActivityDAO
import org.keepchildreninschool.danak.core.database.entity.UserActivityEntity
import org.keepchildreninschool.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class LocalSettingsRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO
) : SettingsRepository {
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

    override suspend fun clearUserProgress(userId: Long, listId: Long) =
        userActivityDAO.clearUserActivity(userId, listId)

    override suspend fun setUserProgress(userId: Long, listId: Long, progress: Int) {
        val unitList = unitListDAO.getUnitList(listId, progress.toLong())
        userActivityDAO.setUserActivity(
            UserActivityEntity(
                userId,
                unitList!!.id,
                System.currentTimeMillis(),
                true
            )
        )
    }
}