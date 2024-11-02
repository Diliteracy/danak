package org.danakapp.danak.feature.settings.data.repository

import io.tempo.Tempo
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.DiagnosticsActivityDAO
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.core.database.entity.UserEntity
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.settings.data.data_source.remote.ReportProgressApiService
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.CredentialDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.DiagnosticsActivityReportActivityDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.DiagnosticsActivityReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.DiagnosticsActivityReportQuestionDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.toProgressReport
import org.danakapp.danak.feature.settings.domain.model.DiagnosticsActivityReportResult
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.model.ProgressReport
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import org.danakapp.danak.feature.settings.data.model.User
import javax.inject.Inject

/**
 * The LocalUserListRepository class is responsible for managing local user and list data.
 * It is injected using the @Inject annotation for dependency injection.
 *
 * This class provides methods for accessing and modifying local user and list.
 *
 * @constructor Injects the dependencies required for the LocalUserListRepository.
 */
class LocalUserListRepository @Inject constructor(
    private val userDAO: UserDAO,
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val diagnosticsActivityDAO: DiagnosticsActivityDAO,
    @Api private val reportProgressApiService: ReportProgressApiService,
    private val unitExtraDataManager: UnitExtraDataManager,
    private val deviceExtraDataManager: DeviceExtraDataManager,
    private val logger: Logger
) : UserListRepository {

    /**
     * Retrieves the count of units for a given list ID.
     *
     * @param listId The ID of the list.
     * @return The count of units for the specified list.
     */
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

    /**
     * Clears the user progress for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     */
    override suspend fun clearUserProgress(userId: Long, listId: Long) =
        userActivityDAO.clearUserActivity(userId, listId)

    /**
     * Sets the user progress for a specific user and list.
     *
     * @param userId   The ID of the user.
     * @param listId   The ID of the list.
     * @param progress The progress value to set.
     */
    override suspend fun setUserProgress(userId: Long, listId: Long, progress: Int) {
        val unitList = unitListDAO.getUnitList(listId, progress.toLong())
        userActivityDAO.setUserActivity(
            UserActivityEntity(
                userId,
                unitList!!.id,
                System.currentTimeMillis(),
                false,
                true,
                0
            )
        )
    }

    /**
     * Retrieves user progress in a list.
     *
     * @param userId   The ID of the user.
     * @param listId   The ID of the list.
     * @return The user progress in the list.
     */
    override suspend fun getUserProgress(userId: Long, listId: Long): ListProgress {
        return ListProgress(
            totalUnitsCount = unitListDAO.getUnitCountByListId(listId).toInt(),
            completedUnitsCount = userActivityDAO
                .getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        )
    }

    /**
     * Reports users' progress by sending a progress report to the API service.
     *
     * @param deviceId The ID of the device.
     * @return result of progress report.
     */
    override suspend fun reportUsersProgress(deviceId: String): ProgressReport {
        val progressData = ProgressReportDto(
            deviceUniversalId = deviceExtraDataManager.deviceUniversalId.takeIf { it != -1L },
            androidId = deviceId,
            users = userActivityDAO.getUsersActivityInLists()
                .groupBy {
                    User(it.userUniversalId, it.userFirstName, it.userLastName, it.userIsArchived)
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
        val result = reportProgressApiService.sendProgressReport(progressData)

        // TODO: Remove this from here
        compareRequestAndResponse(progressData, result)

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

        val token = reportProgressApiService.authenticate(
            CredentialDto(
                userName = BuildConfig.ASSETS_API_USERNAME,
                password = BuildConfig.ASSETS_API_PASSWORD
            )
        ).token
        reportProgressApiService.sendDiagnosticsActivityReport("Bearer $token", reportData)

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
     * Sets the active study list for a specific user.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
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

    /**
     * Compares and reports progress differences between server and client to appmetrica.
     * TODO: Remove this method when it is not needed anymore to debug progress report.
     */
    private fun compareRequestAndResponse(
        request: ProgressReportDto,
        response: ProgressReportDto
    ) {
        val reportData = mutableMapOf<String, String>()

        // 1
        if (request.androidId != response.androidId) {
            reportData["Android Id Mismatch"] =
                "Request: ${request.androidId} - Response: ${response.androidId}"
        }

        // 2 and 4 and 5 and 6
        request.users.forEach { requestUser ->
            requestUser.universalId?.let { requestUserId ->
                val responseUser = response.users.find { it.universalId == requestUserId }
                // 4
                if (requestUserId != responseUser?.universalId) {
                    reportData["User Id Mismatch"] =
                        "Request: $requestUser - Response: $responseUser"
                }

                // 2
                if (requestUser.firstName != responseUser?.firstName) {
                    reportData["User FirstName Mismatch"] =
                        "Request: $requestUser - Response: $responseUser"
                }
                if (requestUser.lastName != responseUser?.lastName) {
                    reportData["User LastName Mismatch"] =
                        "Request: $requestUser - Response: $responseUser"
                }

                // 5
                if (requestUser.activities.size != responseUser?.activities?.size) {
                    reportData["List Count Mismatch"] =
                        "Request: ${requestUser.activities.size} - Response: ${responseUser?.activities?.size}"
                }

                // 6
                requestUser.activities.forEach { requestUserList ->
                    val responseUserList =
                        responseUser?.activities?.find { it.uniqueListName == requestUserList.uniqueListName }
                    if (requestUserList.totalUnitsCount != responseUserList?.totalUnitsCount) {
                        reportData["List Total Units Count Mismatch"] =
                            "Request: $requestUserList - Response: $responseUserList"
                    }
                    if (requestUserList.completedUnitsCount != responseUserList?.completedUnitsCount) {
                        reportData["List Completed Units Count Mismatch"] =
                            "Request: $requestUserList - Response: $responseUserList"
                    }
                }
            }
        }

        // 3
        request.deviceUniversalId?.let {
            if (it != response.deviceUniversalId) {
                reportData["Internal Tablet Id Mismatch"] =
                    "Request: ${request.deviceUniversalId} - Response: ${response.deviceUniversalId}"
            }
        }

        // report
        if (reportData.isNotEmpty()) {
            reportData["Request Data"] = request.toString()
            reportData["Response Data"] = response.toString()
            logger.reportEvent("Problems in progress report", reportData)
        }
    }
}