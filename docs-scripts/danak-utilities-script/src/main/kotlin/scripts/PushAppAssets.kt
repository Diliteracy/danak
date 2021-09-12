package scripts

import io.OpenFileDialog
import org.w3c.dom.NodeList
import utils.ConsoleColors
import utils.SystemUtils
import utils.colorPrint
import java.io.*
import javax.swing.filechooser.FileNameExtensionFilter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.Transformer
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathFactory
import javax.xml.transform.stream.StreamResult

import javax.xml.transform.dom.DOMSource

import javax.xml.transform.TransformerFactory
import kotlin.system.exitProcess


class PushAppAssets {
    private var contentDirectory: String? = null
    private val packageName = "org.kcis.savadd.child_dev_fa"
    private val tempFilePath = "/sdcard/Android/data/$packageName"

    init {
        contentDirectory = OpenFileDialog().checkAndOpen(
                OpenFileDialog.DefAddressEnum.CONTENT,
                "Select Content Directory",
                true,
                null
        )
        if (contentDirectory.isNullOrBlank()) {
            exitProcess(0)
        }
        if (!contentDirectory?.endsWith("/")!!)
            contentDirectory += "/"
    }

    fun pushAllAssets(): Executable {
        return object : Executable {
            override fun entryPoint() {
                createTempFolder()
                removeAssetsFromInternalStorage()
                removeAssetsFromTempDirectory()
                pushAssetsToTempDirectory()
                copyAssetsToInternalStorage()
                removeAssetsFromTempDirectory()

                colorPrint("Done!", ConsoleColors.BLUE_BOLD)
            }
        }
    }

    fun setupDatabase(): Executable {
        return object : Executable {
            override fun entryPoint() {
                createTempFolder()
                setShouldSetupDbInSharedPreferences()

                colorPrint("Done!", ConsoleColors.BLUE_BOLD)
            }
        }
    }

    fun pushDirectory(directoryToBePushed: String? = null): Executable {
        return object : Executable {
            override fun entryPoint() {
                createTempFolder()
                var directory = directoryToBePushed
                if (directory.isNullOrBlank()) {
                    directory = OpenFileDialog().open(
                        "Select Directory",
                        true, null, File(contentDirectory!!)
                    )
                    if (directory.isNullOrBlank()) {
                        exitProcess(0)
                    }
                    directory = directory.substringAfter("src/app/src/main/content/")
                }

                removeAssetsFromInternalStorage(directory)
                removeAssetsFromTempDirectory()
                pushAssetsToTempDirectory(directory)
                copyAssetsToInternalStorage(directory)
                removeAssetsFromTempDirectory()

                colorPrint("Done!", ConsoleColors.BLUE_BOLD)
            }
        }
    }

    private fun createTempFolder() {
        SystemUtils().runAdbCommand("shell mkdir $tempFilePath")
    }

    private fun removeAssetsFromTempDirectory() {
        colorPrint("Removing assets from temp directory...", ConsoleColors.RED)
        SystemUtils().runAdbCommand( "shell rm -rf $tempFilePath")
    }

    private fun removeAssetsFromInternalStorage(directoryToBeRemoved: String? = null) {
        colorPrint("Removing assets from internal storage...", ConsoleColors.RED)
        if (directoryToBeRemoved.isNullOrBlank())
            SystemUtils().runAdbCommand("shell run-as $packageName rm -rf files/assets")
        else
            SystemUtils().runAdbCommand("shell run-as $packageName rm -rf files/assets/$directoryToBeRemoved")
    }

    private fun pushAssetsToTempDirectory(directoryToBePushed: String? = null) {
        colorPrint("Pushing assets to temp directory...", ConsoleColors.GREEN_BOLD)
        if (directoryToBePushed.isNullOrBlank())
            SystemUtils().runAdbCommand("push -p $contentDirectory $tempFilePath/assets")
        else
            SystemUtils().runAdbCommand(
                "push -p $contentDirectory$directoryToBePushed $tempFilePath/assets/$directoryToBePushed")
    }

    private fun copyAssetsToInternalStorage(directoryToBeCopied: String? = null) {
        colorPrint("Copying assets from temp directory to internal storage...", ConsoleColors.GREEN_BOLD)
        SystemUtils().runAdbCommand( "shell run-as $packageName mkdir -p files")
        if (directoryToBeCopied.isNullOrBlank())
            SystemUtils().runAdbCommand("shell run-as $packageName cp -r $tempFilePath/assets files/assets")
        else
            SystemUtils().runAdbCommand("shell run-as $packageName " +
                    "cp -r $tempFilePath/assets/$directoryToBeCopied files/assets/$directoryToBeCopied")
    }

    private fun setShouldSetupDbInSharedPreferences() {
        colorPrint("Manipulating shared preferences...", ConsoleColors.GREEN_BOLD)
        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val xformer: Transformer = TransformerFactory.newInstance().newTransformer()

        SystemUtils().runAdbCommand(
            "shell run-as $packageName cp -r shared_prefs/unit_extra_data.xml $tempFilePath/unit_extra_data.xml")
        SystemUtils().runAdbCommand("pull $tempFilePath/unit_extra_data.xml unit_extra_data.xml")
        SystemUtils().runAdbCommand("shell rm $tempFilePath/unit_extra_data.xml")

        val preferencesFile = File("unit_extra_data.xml")
        var document = documentBuilder.newDocument()
        if (!preferencesFile.exists()) {
            val root = document.createElement("map")
            document.appendChild(root)
        } else {
            document = documentBuilder.parse(preferencesFile)
        }

        val xpath = XPathFactory.newInstance().newXPath()
        val nodes = xpath.evaluate(
                "//*[contains(@name, 'should_update_units_in_db')]",
                document, XPathConstants.NODESET
        ) as NodeList
        if (nodes.length > 0) {
            val node = nodes.item(0)
            node.attributes.getNamedItem("value").nodeValue = "true"
        } else {
            val tag = document.createElement("boolean")
            tag.setAttribute("name", "should_update_units_in_db")
            tag.setAttribute("value", "true")
            document.documentElement.appendChild(tag)
        }
        xformer.transform(DOMSource(document), StreamResult(File("unit_extra_data.xml")))

        SystemUtils().runAdbCommand("push -p unit_extra_data.xml $tempFilePath")
        SystemUtils().runAdbCommand("shell run-as $packageName mkdir -p shared_prefs")
        SystemUtils().runAdbCommand(
            "shell run-as $packageName cp -r $tempFilePath/unit_extra_data.xml shared_prefs/unit_extra_data.xml")
        SystemUtils().runAdbCommand( "shell rm -rf $tempFilePath")
        File("unit_extra_data.xml").delete()
    }

}