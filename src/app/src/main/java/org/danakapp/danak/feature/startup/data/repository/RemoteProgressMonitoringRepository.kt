package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.startup.data.data_source.remote.ProgressMonitoringApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

class RemoteProgressMonitoringRepository @Inject constructor(
    private val userActivityDAO: UserActivityDAO,
    @Api private val progressMonitoringApiService: ProgressMonitoringApiService
) : ProgressMonitoringRepository {
    override suspend fun reportUsersProgress(deviceId: String) {
        progressMonitoringApiService.sendProgressReport(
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
}