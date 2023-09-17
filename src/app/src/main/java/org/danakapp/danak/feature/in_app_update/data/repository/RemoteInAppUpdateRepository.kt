package org.danakapp.danak.feature.in_app_update.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.asset.DownloadService
import org.danakapp.danak.core.cache.AppVersionExtraDataManager
import org.danakapp.danak.di.qualifiers.Download
import org.danakapp.danak.feature.in_app_update.domain.repository.InAppUpdateRepository
import java.io.File
import java.io.InputStream
import javax.inject.Inject

/**
 * The RemoteInAppUpdateRepository class is responsible for managing remote in-app updates.
 * It implements the InAppUpdateRepository interface and is annotated with @Inject for dependency injection.
 */
class RemoteInAppUpdateRepository @Inject constructor(
    @Download private val downloadService: DownloadService,
    private val appVersionExtraDataManager: AppVersionExtraDataManager
) : InAppUpdateRepository {

    /**
     * Sets a reminder for asking the user to update the app.
     *
     * @param reminderDay The number of days for the reminder.
     */
    override fun setReminderForAskToUpdate(reminderDay: Long) {
        appVersionExtraDataManager.askToUpdateReminder = reminderDay
    }

    /**
     * Retrieves the update APK file for a specific version.
     *
     * @param versionName The version name of the update.
     * @return The update APK file if it exists, otherwise null.
     */
    override fun getUpdateApkFile(versionName: String): File? {
        return if (
            AssetUtils.isFileExistsInExternalFilesDirectory("Danak-v$versionName.apk")
        ) {
            AssetUtils.getFileFromExternalFilesDirectory("Danak-v$versionName.apk")
        } else {
            null
        }
    }

    /**
     * Retrieves the available update version name.
     *
     * @return The available update version name if it exists, otherwise null.
     */
    override fun getAvailableUpdateVersionName(): String? {
        return appVersionExtraDataManager.availableUpdateVersionName
    }

    /**
     * Downloads the update APK file for a specific version.
     *
     * @param versionName The version name of the update.
     * @return A flow that emits the progress of the download in percentage.
     * @throws Exception if there is an error during the download process.
     */
    override fun downloadUpdateApkFile(versionName: String) = flow {
        val filePath = "Danak-v$versionName.apk"
        val destinationFile = File(AssetUtils.externalFilesDirectory, "temp-$filePath")
        destinationFile.canonicalFile.parentFile?.mkdirs()
        val response = downloadService.downloadFile(
            url = "${Constants.IN_APP_UPDATE_BASE_URL}${filePath}"
        )

        var progressBytes = 0L
        var inputStream: InputStream? = null
        try {
            inputStream = response.byteStream()
            destinationFile.outputStream().use { outputStream ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var bytes = inputStream.read(buffer)
                while (bytes >= 0) {
                    outputStream.write(buffer, 0, bytes)
                    progressBytes += bytes
                    bytes = inputStream.read(buffer)
                    emit((progressBytes * 100f / response.contentLength()).toInt())
                }
                outputStream.flush()
            }
            destinationFile.renameTo(File(AssetUtils.externalFilesDirectory, filePath))
        } catch (e: Exception) {
            throw e
        } finally {
            inputStream?.close()
        }
    }
        .flowOn(Dispatchers.IO)
}