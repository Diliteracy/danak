package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.feature.startup.domain.model.DiagnosticsActivityReportResult
import org.danakapp.danak.feature.startup.domain.model.ProgressReport

interface ProgressMonitoringRepository {
    /**
     * Reports progress of all users on this device in each list.
     *
     * @param deviceId the id which will be included in report as device id
     * @return result of progress report.
     */
    suspend fun reportUsersProgress(deviceId: String): ProgressReport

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