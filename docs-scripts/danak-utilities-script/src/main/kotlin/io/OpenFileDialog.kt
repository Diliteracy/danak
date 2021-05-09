package io

import java.io.File
import java.io.FileNotFoundException
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class OpenFileDialog(
    private val title: String,
    private val isDir: Boolean?,
    private val filter: FileNameExtensionFilter?
) {
    @Throws(FileNotFoundException::class)
    fun open(): String? {
        with(JFileChooser()) {
            currentDirectory = File(".")
            dialogTitle = title
            fileSelectionMode = when (isDir) {
                true -> JFileChooser.DIRECTORIES_ONLY
                false -> JFileChooser.FILES_ONLY
                null -> JFileChooser.FILES_ONLY
            }
            fileFilter = filter
            isAcceptAllFileFilterUsed = false
            return when (JFileChooser.APPROVE_OPTION) {
                showOpenDialog(null) -> selectedFile.toString()
                else -> null
            }
        }
    }
}