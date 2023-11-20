package org.danakapp.danak.feature.mediaManager.data.repository

import android.util.Log
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.unit.UnitManager
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import org.danakapp.danak.feature.mediaManager.domin.repository.MediaManagerRepository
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

        return AssetUtils.moveFileToDownloadDirectory(file)
    }


}