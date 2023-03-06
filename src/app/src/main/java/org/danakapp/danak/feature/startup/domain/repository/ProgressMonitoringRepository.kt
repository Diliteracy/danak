package org.danakapp.danak.feature.startup.domain.repository

interface ProgressMonitoringRepository {
    /**
     * Reports progress of all users on this device in each list.
     *
     * @param deviceId the id which will be included in report as device id
     */
    suspend fun reportUsersProgress(deviceId: String)
}