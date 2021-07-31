package io

import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import java.io.FileNotFoundException
import java.util.*
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class OpenFileDialog {
    var defaultAddresses: Map<DefAddressEnum, String> = mutableMapOf(
            DefAddressEnum.CONTENT to "./../../src/app/src/main/content/",
            DefAddressEnum.DANAK1 to "./../../src/app/src/main/content/masterlists/community_fa/lists/danak1.xml",
            DefAddressEnum.DANAK2 to "./../../src/app/src/main/content/masterlists/community_fa/lists/danak2.xml",
            DefAddressEnum.CSV to "./../kcis-fc-let-creator/words.csv",
            DefAddressEnum.ROOT to "./../../",
            DefAddressEnum.VID to "./../../src/app/src/main/content/"

    )


    enum class DefAddressEnum {
        CONTENT,
        DANAK1,
        DANAK2,
        LIBRARY,
        CSV,
        ROOT,
        VID
    }

    fun checkAndOpen(
            address: DefAddressEnum,
            title: String,
            isDir: Boolean?,
            filter: FileNameExtensionFilter?,
            baseDirectory: File = File(".")
    ): String? {
        colorPrint("access to the $address directory required...", ConsoleColors.RED)
        val resolvedAddress = defaultAddresses[address]
        if (File(resolvedAddress!!).exists()) {
            colorPrint("Do you want to continue with default directory?(y/n)", ConsoleColors.GREEN_BOLD)
            if (Scanner(System.`in`).next() != "n") {
                colorPrint("Default directory selected...", ConsoleColors.GREEN_BOLD)
                return resolvedAddress
            }
        }
        return open(
                title, isDir, filter, baseDirectory
        )
    }

    @Throws(FileNotFoundException::class)
    fun open(
            title: String,
            isDir: Boolean?,
            filter: FileNameExtensionFilter?,
            baseDirectory: File = File(".")
    ): String? {
        with(JFileChooser()) {
            currentDirectory = baseDirectory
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