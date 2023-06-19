package org.danakapp.danak.feature.settings.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.settings.data.data_source.remote.ReportProgressApiService
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class LocalSettingsRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    @Api private val reportProgressApiService: ReportProgressApiService,
    private val unitExtraDataManager: UnitExtraDataManager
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

    override suspend fun reportUsersProgress(deviceId: String) {
        reportProgressApiService.sendProgressReport(
            ProgressReportDto(
                tabletId = deviceId,
                users = userActivityDAO.getUsersActivityInLists()
                    .groupBy {
                        it.userFirstName to it.userLastName
                    }
                    .map { entry ->
                        UserDto(
                            entry.key.first,
                            entry.key.second,
                            entry.value.map {
                                ActivityDto(
                                    it.uniqueListName,
                                    it.persianListName,
                                    it.totalUnits,
                                    it.completedUnits
                                )
                            })
                    }
            )
        )
    }

    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
    }
}