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

class RemoteInAppUpdateRepository @Inject constructor(
    @Download private val downloadService: DownloadService,
    private val appVersionExtraDataManager: AppVersionExtraDataManager
) : InAppUpdateRepository {
    override fun setReminderForAskToUpdate(reminderDay: Long) {
        appVersionExtraDataManager.askToUpdateReminder = reminderDay
    }

    override fun getUpdateApkFile(versionName: String): File? {
        return if (
            AssetUtils.isFileExistsInExternalFilesDirectory("Danak-v$versionName.apk")
        ) {
            AssetUtils.getFileFromExternalFilesDirectory("Danak-v$versionName.apk")
        } else {
            null
        }
    }

    override fun getAvailableUpdateVersionName(): String? {
        return appVersionExtraDataManager.availableUpdateVersionName
    }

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