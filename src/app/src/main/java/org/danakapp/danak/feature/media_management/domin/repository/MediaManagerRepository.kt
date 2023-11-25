package org.danakapp.danak.feature.media_management.domin.repository

import org.danakapp.danak.core.asset.AssetUtils
import java.io.File

interface MediaManagerRepository {

    fun getAllMediaInDirectory():List<File>

    fun deleteFile(file: File):Boolean

    fun copyFile(file: File) :AssetUtils.CopyFileState
}