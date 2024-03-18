package org.danakapp.danak.feature.media_management.domin.repository

import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.feature.media_management.domin.usecase.FileState
import java.io.File

/**
MediaManagerRepository is an interface that defines methods for managing media files.
 **/
interface MediaManagerRepository {

    fun getAllMediaInDirectory(): List<File>

    fun deleteFile(file: File, userId: Long): Boolean

    fun copyFile(file: File): FileState
}