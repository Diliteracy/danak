package org.danakapp.danak.feature.media_management.data.repository

import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.feature.media_management.domin.repository.MediaManagerRepository
import java.io.File
import javax.inject.Inject

class LocalMediaManagerRepository @Inject constructor() : MediaManagerRepository {

    override fun getAllMediaInDirectory(): List<File> {

        return AssetUtils.getListOfMediaInDirectory().orEmpty()

    }

    override fun deleteFile(file: File): Boolean {

        return AssetUtils.deleteFileInDirectory(file)
    }

    override fun copyFile(file: File): AssetUtils.CopyFileState {

        return AssetUtils.copyFileToDownloadDirectory(file)
    }


}