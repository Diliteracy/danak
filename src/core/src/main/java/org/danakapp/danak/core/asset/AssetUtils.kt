package org.danakapp.danak.core.asset

import android.content.ContentResolver
import android.content.res.AssetFileDescriptor
import android.content.res.Resources
import android.content.res.Resources.NotFoundException
import android.graphics.Typeface
import android.net.Uri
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
}