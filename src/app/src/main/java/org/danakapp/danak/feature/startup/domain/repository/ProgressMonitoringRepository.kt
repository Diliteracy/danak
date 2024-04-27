package org.danakapp.danak.feature.startup.domain.repository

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
}