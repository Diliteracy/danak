package org.danakapp.danak.feature.startup.data.repository

import io.tempo.Tempo
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.core.database.dao.DiagnosticsActivityDAO
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.startup.data.data_source.remote.ProgressMonitoringApiService
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.DiagnosticsActivityReportActivityDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.DiagnosticsActivityReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.DiagnosticsActivityReportQuestionDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.startup.data.data_source.remote.dto.toProgressReport
import org.danakapp.danak.feature.startup.data.model.User
import org.danakapp.danak.feature.startup.domain.model.DiagnosticsActivityReportResult
import org.danakapp.danak.feature.startup.domain.model.ProgressReport
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

/**
 * This class represents a repository for reporting users' progress to a remote progress monitoring system.
 */
class RemoteProgressMonitoringRepository @Inject constructor(
    private val userDAO: UserDAO,
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val diagnosticsActivityDAO: DiagnosticsActivityDAO,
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
                        User(
                            it.userUniversalId,
                            it.userFirstName,
                            it.userLastName,
                            it.userIsArchived
                        )
                    }
                    .map { entry ->
                        UserDto(
                            universalId = entry.key.universalId,
                            firstName = entry.key.firstName,
                            lastName = entry.key.lastName,
                            isArchived = entry.key.isArchived,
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

            userEntity?.universalId = user.universalId
            userEntity?.isArchived = user.isArchived
            userDAO.updateUser(userEntity)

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
     * Reports diagnostics activity of all users on this device in each list.
     *
     * @param deviceId the id which will be included in report as device id
     * @return result of the diagnostics activity report
     */
    override suspend fun reportUsersDiagnosticsActivity(deviceId: String): DiagnosticsActivityReportResult {
        val storedActivities = diagnosticsActivityDAO.getUnsyncedDiagnosticsActivities()
        val reportData = DiagnosticsActivityReportDto(
            deviceUniversalId = deviceExtraDataManager.deviceUniversalId.takeIf { it != -1L },
            androidId = deviceId,
            activities = storedActivities.map { activity ->
                DiagnosticsActivityReportActivityDto(
                    userId = activity.user.universalId!!,
                    diagnosticsUnitId = activity.unitAndList.unit.id,
                    uniqueListName = activity.unitAndList.list.name,
                    diagnosticsUnitStepInList = activity.unitAndList.unitList.step,
                    totalQuestionsCount = activity.diagnosticsActivity.totalQuestionsCount,
                    wrongQuestionsCount = activity.diagnosticsActivity.wrongAnswersCount,
                    doneTimestamp = activity.diagnosticsActivity.doneTimestamp,
                    isDoneTimestampReliable = activity.diagnosticsActivity.isDoneTimestampReliable,
                    questions = activity.questions.map { question ->
                        DiagnosticsActivityReportQuestionDto(
                            eventId = question.eventId,
                            parameters = question.params.split("|"),
                            correctAnswers = question.correctAnswer.split("|"),
                            result = question.result.name
                        )
                    }
                )
            }
        )

        val token = progressMonitoringApiService.authenticate(
            CredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        ).token
        progressMonitoringApiService.sendDiagnosticsActivityReport("Bearer $token", reportData)

        return DiagnosticsActivityReportResult(
            syncedActivitiesIds = storedActivities.map { it.diagnosticsActivity.id },
            syncTimestamp = Tempo.nowOrNull() ?: System.currentTimeMillis()
        )
    }

    /**
     * Retrieves number of diagnostics activities that are on device but are not synced with
     * server yet for all user in all lists.
     *
     * @return The number of unsynced diagnostics activities.
     */
    override suspend fun getUnsyncedDiagnosticsActivityCount(): Int {
        return diagnosticsActivityDAO.countUnsyncedDiagnosticsActivities().toInt()
    }

    /**
     * Sets sync with server timestamp for given diagnostics activities
     *
     * @param diagnosticsActivityReportResult The result of the sync operation that
     * timestamps must set according to it
     */
    override suspend fun setSyncTimestampForDiagnosticsActivities(
        diagnosticsActivityReportResult: DiagnosticsActivityReportResult
    ) {
        diagnosticsActivityDAO.updateServerSyncTimestamp(
            diagnosticsActivityReportResult.syncedActivitiesIds,
            diagnosticsActivityReportResult.syncTimestamp
        )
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