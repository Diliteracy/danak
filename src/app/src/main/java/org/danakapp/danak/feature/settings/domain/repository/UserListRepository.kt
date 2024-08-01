package org.danakapp.danak.feature.settings.domain.repository

import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.model.ProgressReport
import org.danakapp.danak.feature.settings.domain.model.DiagnosticsActivityReportResult

interface UserListRepository {
    /**
     * Returns units count of given list.
     *
     * @param listId
     * @return The number of units in the specified list.
     */
    suspend fun getUnitsCount(listId: Long): Int

    /**
     * Removes user progress in given list.
     *
     * @param userId
     * @param listId
     */
    suspend fun clearUserProgress(userId: Long, listId: Long)

    /**
     * Sets progress of user in list.
     *
     * @param userId
     * @param listId
     * @param progress
     */
    suspend fun setUserProgress(userId: Long, listId: Long, progress: Int)

    /**
     * Retrieves progress of user in a list.
     *
     * @param userId The id of user.
     * @param listId The id of list.
     * @return An object containing information about user's progress in list.
     */
    suspend fun getUserProgress(userId: Long, listId: Long): ListProgress

    /**
     * Reports progress of all users on this device in each list.
     *
     * @param deviceId
     * @return result of progress report.
     */
    suspend fun reportUsersProgress(deviceId: String): ProgressReport

    /**
     * Changes active study list of given user with given list id.
     *
     * @param userId
     * @param listId
     */
    suspend fun setActiveStudyList(userId: Long, listId: Long)

    /**
     * Updates local database by values returned from server.
     *
     * @param progressReport values that returned from server.
     */
    suspend fun updateLocalDatabase(progressReport: ProgressReport)

    /**
     * Reports diagnostics activity of all users on this device in each list.
     *
     * @param deviceId the id which will be included in report as device id
     * @return result of the diagnostics activity report
     */
    suspend fun reportUsersDiagnosticsActivity(deviceId: String): DiagnosticsActivityReportResult

    /**
     * Retrieves number of diagnostics activities that are on device but are not synced with
     * server yet for all user in all lists.
     *
     * @return The number of unsynced diagnostics activities.
     */
    suspend fun getUnsyncedDiagnosticsActivityCount(): Int

    /**
     * Sets sync with server timestamp for given diagnostics activities
     *
     * @param diagnosticsActivityReportResult The result of the sync operation that
     * timestamps must set according to it
     */
    suspend fun setSyncTimestampForDiagnosticsActivities(
        diagnosticsActivityReportResult: DiagnosticsActivityReportResult
    )
}