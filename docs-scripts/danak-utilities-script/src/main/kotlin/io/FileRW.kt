package io

import java.io.BufferedWriter
import java.io.File
import java.io.FileNotFoundException

class FileRW(private val path: String) {
    fun readFileAsLinesUsingReadLines(): List<String> = File(path).readLines()
    fun readFileAsLinesUsingReadLines(file:File): List<String> = file.readLines()
    fun readFileDirectlyAsText(): String = File(path).readText(Charsets.UTF_8)
    fun readFileBufferWriter(): BufferedWriter = File(path).bufferedWriter()
    fun makeFileIfExists(path: String): File {
        val file = File(path)
        if (file.exists()) return file
        throw FileNotFoundException()
    }
}