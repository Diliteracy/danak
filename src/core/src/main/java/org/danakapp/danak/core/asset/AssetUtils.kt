package org.danakapp.danak.core.asset

import android.content.ContentResolver
import android.content.res.AssetFileDescriptor
import android.content.res.Resources
import android.content.res.Resources.NotFoundException
import android.graphics.Typeface
import android.net.Uri
import android.os.Environment
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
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

    /**
     * This function is used to open an AssetFileDescriptor for a given Uri and mode.
     *
     * @param uri The Uri of the file.
     * @param mode The mode in which the file should be opened.
     * @return An AssetFileDescriptor for the specified Uri and mode.
     *
     */
    fun openAssetFileDescriptor(uri: Uri, mode: String) =
        contentResolver.openAssetFileDescriptor(uri, mode)

    /**
     * This function is used to retrieve an AssetFileDescriptor for a given file path.
     *
     * @param path The path of the file.
     * @return An AssetFileDescriptor for the specified file path, or null if the file cannot be found.
     *
     */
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

    /**
     * This function is used to retrieve an InputStream for a given file path.
     *
     * @param path The path of the file.
     * @return An InputStream for the specified file path, or null if the file cannot be found.
     *
     */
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
                return contentResolver.openInputStream(Uri.fromFile(f))
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        return null
    }

    /**
     * This function is used to retrieve an InputStream for a given content uri.
     *
     * @param uri The content uri.
     * @return An InputStream if there is a file, null otherwise.
     */
    fun getInputStreamFromContentUri(uri: Uri): InputStream? {
        return try {
            contentResolver.openInputStream(uri)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * This function is used to check if a file exists at the specified path.
     *
     * @param path The path of the file.
     * @return True if the file exists, false otherwise.
     */
    fun isFileExistsAtPath(path: String) = getInputStreamForPath(path) != null

    /**
     * This function is used to read the contents of a text file from a resource.
     *
     * @param resourceId The ID of the resource.
     * @return The contents of the text file as a string.
     *
     */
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

    /**
     * This function is used to get the file path for a temporary file.
     *
     * @return The file path for the temporary file, or null if an error occurs.
     */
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

    /**
     * This function is used to delete empty files in the play zone video directory.
     */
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

    /**
     * This function is used to clean up temporary files.
     */
    fun cleanUpTempFiles() {
        val files = cacheDirectory.listFiles()
        for (file in files!!) {
            file.delete()
        }
    }

    /**
     * This function is used to get the path to a media file.
     *
     * @param mediaFileName The name of the media file.
     * @return The path to the media file.
     */
    fun getPathToMedia(mediaFileName: String) =
        playZoneMediaDirectory.absolutePath + "/" + mediaFileName


    /**
     * This function is used to check if a file exists in the external files directory.
     *
     * @param filePath The path of the file.
     * @return True if the file exists, false otherwise.
     */
    fun isFileExistsInExternalFilesDirectory(filePath: String) =
        externalFilesDirectory != null && File(externalFilesDirectory, filePath).exists()

    /**
     * This function is used to get a file from the external files directory.
     *
     * @param filePath The path of the file.
     * @return The file object.
     *
     */
    fun getFileFromExternalFilesDirectory(filePath: String) =
        File(externalFilesDirectory, filePath)


    /**
     * This function is used to read the contents of a text file that is in assets folder in apk.
     *
     * @param fileName The name of the text file in assets folder in apk.
     * @return The contents of the text file.
     */
    fun readTextFileFromApkAssets(fileName: String): String? {
        return try {
            resources.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            null
        }
    }

    fun getListOfMediaInDirectory(): List<File>? {
        deleteEmptyFilesInPlayZoneVideoDirectory()
        return playZoneMediaDirectory.listFiles()?.asList()
            ?.filterNot { it.name.startsWith("thumb") || it.name.startsWith("doodle") }

    }

    fun deleteFileInDirectory(file: File): Boolean {
        playZoneMediaDirectory.listFiles()?.asList()?.find { it == file }.let {
            val isFileDeleted = file.delete()
            if (isFileDeleted) {

                getThumbOfFile(it)?.delete()
            }
            return isFileDeleted
        }
    }

    fun getThumbOfFile(file: File?): File? {
        return playZoneMediaDirectory.listFiles()?.asList()?.find {
            it.name.contains(file!!.name.split(".").first()) &&
                    it.name.contains(".jpg")
        }
    }


    fun copyFileToDownloadDirectory(file: File): CopyFileState {
        return copyTheFile(playZoneMediaDirectory.path, "/${file.name}", copyPath())

    }

    private fun copyTheFile(
        inputPath: String,
        inputFile: String,
        outputPath: String
    ): CopyFileState {
        val inputStream: InputStream?
        val out: OutputStream?
        try {

            val dir = File(outputPath)
            if (!dir.exists()) {
                dir.mkdirs()
            }
            inputStream = FileInputStream(inputPath + inputFile)
            out = FileOutputStream(outputPath + inputFile)
            val buffer = ByteArray(1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                out.write(buffer, 0, read)
            }
            inputStream.close()

            out.flush()
            out.close()

            return CopyFileState.Copied
        } catch (e: java.lang.Exception) {
            return if (e.message?.contains("Permission denied") == true)
                CopyFileState.PermissionDenied
            else CopyFileState.Error

        }
    }

    private fun isSdCardAvailable(): Boolean {
        val isSDPresent = Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED
        val isSDSupportedDevice = Environment.isExternalStorageRemovable()
        return isSDPresent && isSDSupportedDevice
    }

    fun copyPath(): String {
        val downloadDirectory =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath
        val danakDirectory = "/Danak/"
        val destinedDirectory = if (isSdCardAvailable()) (System.getenv("SECONDARY_STORAGE")
            ?: downloadDirectory) + danakDirectory
        else downloadDirectory + danakDirectory

        if (!File(destinedDirectory).isDirectory)
            File(destinedDirectory).mkdir()

        return destinedDirectory
    }

    sealed class CopyFileState {
        object Copied : CopyFileState()
        object Error : CopyFileState()
        object PermissionDenied : CopyFileState()
    }
}
