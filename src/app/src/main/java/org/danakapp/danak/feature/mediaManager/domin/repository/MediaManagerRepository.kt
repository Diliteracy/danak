package org.danakapp.danak.feature.mediaManager.domin.repository

import java.io.File

interface MediaManagerRepository {

    fun getAllMediaInDirectory():List<File>

    fun deleteFile(file: File):Boolean
    fun moveFile(file: File) :Int
}