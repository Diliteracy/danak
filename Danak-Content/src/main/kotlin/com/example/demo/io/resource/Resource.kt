package service.io.resource

import java.nio.file.Path

interface Resource {
    fun getResourceAsRawText(path: String): String
    fun write(path: String, content: String): Path?
    fun getResourceLinesAsList(path: String): List<String>
    fun writeList(path: String, list: List<String>)
}