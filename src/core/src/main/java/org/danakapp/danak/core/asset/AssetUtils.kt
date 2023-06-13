package org.danakapp.danak.core.asset

import android.content.ContentResolver
import android.content.res.AssetFileDescriptor
import android.content.res.Resources
import android.content.res.Resources.NotFoundException
import android.graphics.Typeface
import android.net.Uri
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.progress.ProgressMonitor
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.logging.Level
import java.util.logging.Logger

object AssetUtils {
    lateinit var assetsRoot: File
    lateinit var cacheDirectory: File
    lateinit var playZoneVideoDirectory: File
    lateinit var playZoneMediaDirectory: File
    lateinit var contentResolver: ContentResolver
    lateinit var standardTypeFace: Typeface
    lateinit var resources: Resources
    var externalFilesDirectory: File? = null

    fun openAssetFileDescriptor(uri: Uri, mode: String) =
        contentResolver.openAssetFileDescriptor(uri, mode)

    fun getAssetFileDescriptorForPath(path: String): AssetFileDescriptor? {
        try {
            val file = File(assetsRoot, path)
            if (file.exists()) {
                val uri = Uri.fromFile(file)
                return contentResolver.openAssetFileDescriptor(uri, "r")
            }
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }

        // shaheen bcz of problem with finding files in downloads assets
        try {
            return contentResolver
                .openAssetFileDescriptor(Uri.fromFile(File(path)), "r")
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }

        return null
    }

    fun getInputStreamForPath(path: String?): InputStream? {
        if (path == null) return null

        try {
            val file = File(assetsRoot, path)
            if (file.exists()) {
                return FileInputStream(file)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }

        try {
            val f = File(path)
            if (f.exists()) {
                val fd = contentResolver.openAssetFileDescriptor(Uri.fromFile(f), "r")
                val inputStream = fd?.createInputStream()
                fd?.close()
                return inputStream
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return null
    }

    fun isFileExistsAtPath(path: String) = getInputStreamForPath(path) != null

    fun readTextFileFromResource(resourceId: Int): String {
        val body = StringBuilder()

        try {
            val inputStream = resources.openRawResource(resourceId)
            val inputStreamReader = InputStreamReader(inputStream)
            val bufferedReader = BufferedReader(inputStreamReader)
            var nextLine: String?
            while (bufferedReader.readLine().also { nextLine = it } != null) {
                body.append(nextLine)
                body.append('\n')
            }
        } catch (e: IOException) {
            throw RuntimeException(
                "Could not open resource: $resourceId", e
            )
        } catch (nfe: NotFoundException) {
            throw RuntimeException("Resource not found: $resourceId", nfe)
        }

        return body.toString()
    }

    fun getFilePathForTempFile(): String? {
        val fileName = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(Date())
        try {
            val outputFile = File.createTempFile(fileName, ".tmp", cacheDirectory)
            return outputFile.path
        } catch (exception: java.lang.Exception) {
            val logger = Logger.getAnonymousLogger()
            logger.log(Level.SEVERE, "Error in filePathForTempFile", exception)
        }
        return null
    }

    fun deleteEmptyFilesInPlayZoneVideoDirectory() {
        try {
            for (file in playZoneVideoDirectory.listFiles()!!) {
                if (file.length() == 0L) file.delete()
            }
        } catch (exception: java.lang.Exception) {
            val logger = Logger.getAnonymousLogger()
            logger.log(Level.SEVERE, "Error in deleteEmptyFilesInFolder", exception)
        }
    }

    fun cleanUpTempFiles() {
        val files = cacheDirectory.listFiles()
        for (file in files!!) {
            file.delete()
        }
    }

    fun getPathToMedia(mediaFileName: String) =
        playZoneMediaDirectory.absolutePath + "/" + mediaFileName

    fun isFileExistsInExternalFilesDirectory(filePath: String) =
        externalFilesDirectory != null && File(externalFilesDirectory, filePath).exists()

    fun getFileFromExternalFilesDirectory(filePath: String) =
        File(externalFilesDirectory, filePath)

    fun readTextFileFromZipFile(zipFile: File, zipPassword: String, filePath: String): String {
        val zip = ZipFile(zipFile, zipPassword.toCharArray())
        val fileHeader = zip.getFileHeader(filePath)
        return zip.getInputStream(fileHeader).bufferedReader().use { it.readText() }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun extractDirectoryFromZipFile(
        zipFile: File,
        zipPassword: String,
        directoryPath: String,
        destinationPath: String,
        includeDirectory: Boolean = false
    ): Flow<ExtractProgress> {
        val zip = ZipFile(zipFile, zipPassword.toCharArray())
        val progressMonitor = zip.progressMonitor

        zip.isRunInThread = true

        zip.extractFile(
            directoryPath,
            destinationPath,
            if (!includeDirectory) "/" else null
        )

        return callbackFlow {
            while (progressMonitor.state != ProgressMonitor.State.READY) {
                send(ExtractProgress.InProgress(progressMonitor.percentDone))
            }

            when (progressMonitor.result) {
                ProgressMonitor.Result.SUCCESS -> {
                    send(ExtractProgress.Completed)
                }
                ProgressMonitor.Result.ERROR -> {
                    send(ExtractProgress.Failed(progressMonitor.exception))
                }
                ProgressMonitor.Result.CANCELLED -> {
                    send(ExtractProgress.Cancelled)
                }
                else -> {}
            }

            awaitClose()
        }
    }

    sealed class ExtractProgress {
        data class InProgress(val progressPercentage: Int) : ExtractProgress()
        object Completed : ExtractProgress()
        data class Failed(val error: Throwable) : ExtractProgress()
        object Cancelled : ExtractProgress()
    }
}