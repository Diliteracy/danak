package org.danakapp.danak.feature.in_app_update.domain.repository

import kotlinx.coroutines.flow.Flow
import java.io.File

interface InAppUpdateRepository {
    /**
     * Sets a day for reminder for asking to update app.
     *
     * @param reminderDay reminder day to ask for update again.
     */
    fun setReminderForAskToUpdate(reminderDay: Long)

    /**
     * Returns apk file of the given version if available.
     *
     * @param versionName will search for apk file for this version
     * @return apk file if it is available, null otherwise.
     */
    fun getUpdateApkFile(versionName: String): File?

    /**
     * Returns available update version name.
     *
     * @return available update version name, null if no update is available.
     */
    fun getAvailableUpdateVersionName(): String?

    /**
     * Downloads update apk file.
     *
     * @param versionName version of apk file to be downloaded.
     * @return flow of download percentage.
     */
    fun downloadUpdateApkFile(versionName: String): Flow<Int>
}