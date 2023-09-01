package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.startup.data.data_source.remote.ProgressMonitoringApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

/**
 * This class represents a repository for reporting users' progress in a remote progress monitoring system.
 *
 * It implements the [ProgressMonitoringRepository] interface and provides a method for reporting users' progress.
 *
 * @param userActivityDAO The DAO for retrieving user activities.
 * @param progressMonitoringApiService The API service for sending progress reports.
 * @see ProgressMonitoringRepository
 */
class RemoteProgressMonitoringRepository @Inject constructor(
    private val userActivityDAO: UserActivityDAO,
    @Api private val progressMonitoringApiService: ProgressMonitoringApiService
) : ProgressMonitoringRepository {

    /**
     * Reports users' progress to the remote progress monitoring system.
     *
     * This method retrieves the users' activity from the [UserActivityDAO] and groups them by user name.
     * It then maps the grouped activities to [UserDto] objects and sends the progress report to the [ProgressMonitoringApiService].
     *
     * @param deviceId The ID of the device reporting the progress.
     * @throws IOException if there is an error sending the progress report.
     * @see UserActivityDAO
     * @see ProgressMonitoringApiService
     * @see UserDto
     * @see ActivityDto
     */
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