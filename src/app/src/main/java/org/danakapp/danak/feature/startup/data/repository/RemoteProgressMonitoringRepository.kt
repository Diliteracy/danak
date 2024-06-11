package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.startup.data.data_source.remote.ProgressMonitoringApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.toProgressReport
import org.danakapp.danak.feature.startup.domain.model.ProgressReport
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

/**
 * This class represents a repository for reporting users' progress in a remote progress monitoring system.
 *
 * It implements the [ProgressMonitoringRepository] interface and provides a method for reporting users' progress.
 *
 * @param userDAO The DAO for retrieving users' data.
 * @param listDAO The DAO for retrieving lists' data.
 * @param unitListDAO The DAO for retrieving unitLists' data.
 * @param userActivityDAO The DAO for retrieving user activities.
 * @param progressMonitoringApiService The API service for sending progress reports.
 * @param deviceExtraDataManager The manager that is responsible for managing preferences related to device.
 * @see ProgressMonitoringRepository
 */
class RemoteProgressMonitoringRepository @Inject constructor(
    private val userDAO: UserDAO,
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    @Api private val progressMonitoringApiService: ProgressMonitoringApiService,
    private val deviceExtraDataManager: DeviceExtraDataManager
) : ProgressMonitoringRepository {

    /**
     * Reports users' progress to the remote progress monitoring system.
     *
     * This method retrieves the users' activity from the [UserActivityDAO] and groups them by user name.
     * It then maps the grouped activities to [UserDto] objects and sends the progress report to the [ProgressMonitoringApiService].
     *
     * @param deviceId The ID of the device reporting the progress.
     * @return result of progress report.
     */
    override suspend fun reportUsersProgress(deviceId: String): ProgressReport {
        val result = progressMonitoringApiService.sendProgressReport(
            ProgressReportDto(
                deviceUniversalId = deviceExtraDataManager.deviceUniversalId.takeIf { it != -1L },
                androidId = deviceId,
                users = userActivityDAO.getUsersActivityInLists()
                    .groupBy {
                        Triple(it.userUniversalId, it.userFirstName, it.userLastName)
                    }
                    .map { entry ->
                        UserDto(
                            universalId = entry.key.first,
                            firstName = entry.key.second,
                            lastName = entry.key.third,
                            activities = entry.value.map {
                                ActivityDto(
                                    uniqueListName = it.uniqueListName,
                                    persianListName = it.persianListName,
                                    totalUnitsCount = it.totalUnits,
                                    completedUnitsCount = it.completedUnits,
                                    appVersionName = BuildConfig.VERSION_NAME
                                )
                            })
                    }
            )
        )

        return result.toProgressReport()
    }

    /**
     * Updates local database by values returned from server.
     *
     * @param progressReport values that returned from server.
     */
    override suspend fun updateLocalDatabase(progressReport: ProgressReport) {
        progressReport.deviceUniversalId?.let {
            deviceExtraDataManager.deviceUniversalId = it
        }
        progressReport.users.forEach { user ->
            val userEntity = getUserFromLocalDatabase(
                universalId = user.universalId!!,
                firstName = user.firstName,
                lastName = user.lastName
            )
            if (userEntity?.universalId == null) {
                // set user's universal id into local database
                userEntity?.universalId = user.universalId
                userDAO.updateUser(userEntity)
            }

            user.activities.forEach { activity ->
                val listId = listDAO.getListIdByName(activity.uniqueListName)!!
                val unitList = unitListDAO.getUnitList(
                    listId = listId,
                    step = activity.completedUnitsCount
                )

                if (unitList != null && userEntity != null) {
                    val localActivity = userActivityDAO.getLastUserActivityStepInList(
                        userId = userEntity.id,
                        listId = listId
                    ) ?: 0
                    if (localActivity < activity.completedUnitsCount) {
                        userActivityDAO.setUserActivity(
                            UserActivityEntity(
                                userEntity.id,
                                unitList.id,
                                System.currentTimeMillis(),
                                false,
                                true,
                                0
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * Retrieves user entity from local database.
     *
     * @param universalId The universal id of the user.
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     */
    private suspend fun getUserFromLocalDatabase(
        universalId: Long,
        firstName: String,
        lastName: String
    ): UserEntity? {
        var userEntity = userDAO.getUserByUniversalId(universalId)
        if (userEntity == null) {
            userEntity = userDAO.getUserName(firstName, lastName)
            return userEntity
        }
        return userEntity
    }
}