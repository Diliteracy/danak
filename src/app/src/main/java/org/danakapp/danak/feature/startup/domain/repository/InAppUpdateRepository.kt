package org.danakapp.danak.feature.startup.domain.repository

import org.danakapp.danak.feature.startup.domain.model.AppVersion

interface InAppUpdateRepository {
    /**
     * Retrieves last available App version information.
     *
     * @return object consisting information about last available version.
     */
    suspend fun retrieveLastAvailableAppVersion(): AppVersion

    /**
     * Returns available App update version code.
     *
     * @return version code of available update, null if nothing is available.
     */
    fun getAvailableUpdateVersionCode(): Int?

    /**
     * Saves available update version for later use.
     *
     * @param version version to be saved.
     */
    fun setAvailableUpdateVersion(version: AppVersion)

    /**
     * Returns the day that should update asked again.
     *
     * @return reminder day for asking to update, null if nothing is set.
     */
    fun getAskToUpdateReminderDay(): Long?
}