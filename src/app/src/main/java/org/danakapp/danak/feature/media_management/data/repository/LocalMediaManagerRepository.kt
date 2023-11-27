package org.danakapp.danak.feature.media_management.data.repository

import androidx.lifecycle.SavedStateHandle
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.PlayZoneMediaManager
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import org.danakapp.danak.feature.media_management.domin.usecase.FileState
import org.danakapp.danak.feature.play_zone.domain.model.toDoodleMedia
import org.danakapp.danak.feature.play_zone.domain.model.toTypeWriteMedia
import org.danakapp.danak.feature.play_zone.domain.model.toVideoMedia
import org.danakapp.danak.util.mapperCopyFileStateToFileState
import java.io.File
import javax.inject.Inject

/**
LocalMediaManagerRepository is a class that injects a PlayZoneMediaManager and provides methods for managing media files on the local device.
@param playZoneMediaManager the PlayZoneMediaManager to use for managing media files on the local device
@constructor creates a new LocalMediaManagerRepository instance with the specified PlayZoneMediaManager
@throws IllegalArgumentException if the playZoneMediaManager parameter is null
 **/
class LocalMediaManagerRepository @Inject constructor(
    private val playZoneMediaManager: PlayZoneMediaManager
) : MediaManagerRepository {

    /**
    Retrieves a list of all media files in the directory.
     **/
    override fun getAllMediaInDirectory(): List<File> {

        return AssetUtils.getListOfMediaInDirectory().orEmpty()

    }

    /**
    Deletes the specified file and updates the user's play zone media list accordingly.
     **/
    override fun deleteFile(
        file: File,
        userId: Long
    ): Boolean {
        val result = AssetUtils.deleteFileInDirectory(file)
        if (result) {
            val medias = playZoneMediaManager.getUserPlayZoneMedias(userId)

            playZoneMediaManager.deletePlayZoneMedia(
                userId,
                medias.find { it["video"] == file.name })
        }

        return result
    }

    /**
    Copies the specified file to the download directory and returns a FileState object representing the result of the copy operation.
     **/
    override fun copyFile(file: File): FileState {
        return mapperCopyFileStateToFileState(AssetUtils.copyFileToDownloadDirectory(file))
    }


}