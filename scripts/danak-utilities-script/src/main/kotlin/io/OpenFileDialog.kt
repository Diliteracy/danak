package io

import Ui
import java.awt.Color
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.system.exitProcess

class OpenFileDialog {
    var defaultAddresses: Map<DefAddressEnum, String> = mutableMapOf(
            DefAddressEnum.CONTENT to "./../../src/app/src/main/content/",
            DefAddressEnum.DANAK1 to "./../../src/app/src/main/content/masterlists/community_fa/lists/danak1.xml",
            DefAddressEnum.DANAK2 to "./../../src/app/src/main/content/masterlists/community_fa/lists/danak2.xml",
            DefAddressEnum.CSV to "./../kcis-fc-let-creator/words.csv",
            DefAddressEnum.ROOT to "./../../",
            DefAddressEnum.SRC to "./../../src/",
            DefAddressEnum.VID to "./../../src/app/src/main/content/",
            DefAddressEnum.UNITS to "./../../src/app/src/main/content/masterlists/units"
    )


    enum class DefAddressEnum {
        CONTENT,
        DANAK1,
        DANAK2,
        LIBRARY,
        CSV,
        ROOT,
        SRC,
        VID,
        UNITS
    }

    fun checkAndOpen(
            address: DefAddressEnum,
            title: String,
            isDir: Boolean?,
            filter: FileNameExtensionFilter?,
            baseDirectory: File = File(".")
    ): String? {
        Ui.println("access to the $address directory required...", Color.RED)
        val resolvedAddress = defaultAddresses[address]
        if (File(resolvedAddress!!).exists()) {
            if (Ui.showInputDialog(title, "Do you want to continue with default directory?(y/n)") as String != "n") {
                Ui.println("Default directory selected...", Color.GREEN)
                return resolvedAddress
            }
        }
        return Ui.showOpenFileDialog(
                title, isDir, filter, baseDirectory
        )
    }
}

fun getRootDirectory(): String {
    var rootDirectory = OpenFileDialog().checkAndOpen(
        OpenFileDialog.DefAddressEnum.ROOT,
        "Select Root Directory",
        true,
        null
    )
    if (rootDirectory.isNullOrBlank()) {
        exitProcess(0)
    }
    if (!rootDirectory.endsWith("/"))
        rootDirectory += "/"
    return rootDirectory
}

fun getSrcDirectory(): String {
    var srcDirectory = OpenFileDialog().checkAndOpen(
        OpenFileDialog.DefAddressEnum.SRC,
        "Select Src Directory",
        true,
        null
    )
    if (srcDirectory.isNullOrBlank()) {
        exitProcess(0)
    }
    if (!srcDirectory.endsWith("/"))
        srcDirectory += "/"
    return srcDirectory
}

fun getContentDirectory(): String {
    var contentDirectory = OpenFileDialog().checkAndOpen(
        OpenFileDialog.DefAddressEnum.CONTENT,
        "Select Content Directory",
        true,
        null
    )
    if (contentDirectory.isNullOrBlank()) {
        exitProcess(0)
    }
    if (!contentDirectory.endsWith("/"))
        contentDirectory += "/"
    return contentDirectory
}

fun getUnitsDirectory(): String {
    var unitsDirectory = OpenFileDialog().checkAndOpen(
        OpenFileDialog.DefAddressEnum.UNITS,
        "Select Units Directory",
        true,
        null
    )
    if (unitsDirectory.isNullOrBlank()) {
        exitProcess(0)
    }
    if (!unitsDirectory.endsWith("/"))
        unitsDirectory += "/"
    return unitsDirectory
}