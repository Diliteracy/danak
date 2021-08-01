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
    }

    fun pushAllAssets(): Executable {
        return object : Executable {
            override fun entryPoint() {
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
                setShouldSetupDbInSharedPreferences()

                colorPrint("Done!", ConsoleColors.BLUE_BOLD)
            }
        }
    }

    fun pushDirectory(): Executable {
        return object : Executable {
            override fun entryPoint() {
                var directory = OpenFileDialog().open(
                        "Select Directory",
                        true, null, File(contentDirectory!!)
                )
                if (directory.isNullOrBlank()) {
                    exitProcess(0)
                }
                directory = directory.substringAfter("src/app/src/main/content/")

                removeAssetsFromInternalStorage(directory)
                removeAssetsFromTempDirectory(directory)
                pushAssetsToTempDirectory(directory)
                copyAssetsToInternalStorage(directory)
                removeAssetsFromTempDirectory(directory)

                colorPrint("Done!", ConsoleColors.BLUE_BOLD)
            }
        }
    }

    private fun removeAssetsFromTempDirectory(directoryToBeRemoved: String? = null) {
        colorPrint("Removing assets from temp directory...", ConsoleColors.RED)
        if (directoryToBeRemoved.isNullOrBlank())
            SystemUtils().runCommand(System.getenv("adb") + " shell rm -rf /data/local/tmp/assets")
        else
            SystemUtils().runCommand(
                    System.getenv("adb") +
                            " shell rm -rf /data/local/tmp/assets/$directoryToBeRemoved"
            )
    }

    private fun removeAssetsFromInternalStorage(directoryToBeRemoved: String? = null) {
        colorPrint("Removing assets from internal storage...", ConsoleColors.RED)
        if (directoryToBeRemoved.isNullOrBlank())
            SystemUtils().runCommand(
                    System.getenv("adb") +
                            " shell run-as org.kcis.savadd.child_dev_fa rm -rf files/assets"
            )
        else
            SystemUtils().runCommand(
                    System.getenv("adb") +
                            " shell run-as org.kcis.savadd.child_dev_fa rm -rf files/assets/$directoryToBeRemoved"
            )
    }

    private fun pushAssetsToTempDirectory(directoryToBePushed: String? = null) {
        colorPrint("Pushing assets to temp directory...", ConsoleColors.GREEN_BOLD)
        if (directoryToBePushed.isNullOrBlank())
            SystemUtils().runCommand(
                    System.getenv("adb") +
                            " push -p $contentDirectory /data/local/tmp/assets"
            )
        else
            SystemUtils().runCommand(
                    System.getenv("adb") +
                            " push -p $contentDirectory/$directoryToBePushed /data/local/tmp/assets/$directoryToBePushed"
            )
    }

    private fun copyAssetsToInternalStorage(directoryToBeCopied: String? = null) {
        colorPrint("Copying assets from temp directory to internal storage...", ConsoleColors.GREEN_BOLD)
        SystemUtils().runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa mkdir -p files")
        if (directoryToBeCopied.isNullOrBlank())
            SystemUtils().runCommand(
                    System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                            "cp -r /data/local/tmp/assets files/assets"
            )
        else
            SystemUtils().runCommand(
                    System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                            "cp -r /data/local/tmp/assets/$directoryToBeCopied files/assets/$directoryToBeCopied"
            )
    }

    private fun setShouldSetupDbInSharedPreferences() {
        colorPrint("Manipulating shared preferences...", ConsoleColors.GREEN_BOLD)
        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val xformer: Transformer = TransformerFactory.newInstance().newTransformer()

        SystemUtils().runCommand(
                System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                        "cp -r shared_prefs/unit_extra_data.xml /data/local/tmp/unit_extra_data.xml"
        )
        SystemUtils().runCommand(System.getenv("adb") + " pull /data/local/tmp/unit_extra_data.xml unit_extra_data.xml")
        SystemUtils().runCommand(System.getenv("adb") + " shell rm /data/local/tmp/unit_extra_data.xml")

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

        SystemUtils().runCommand(System.getenv("adb") + " push -p unit_extra_data.xml /data/local/tmp")
        SystemUtils().runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa mkdir -p shared_prefs")
        SystemUtils().runCommand(
                System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                        "cp -r /data/local/tmp/unit_extra_data.xml shared_prefs/unit_extra_data.xml"
        )
        SystemUtils().runCommand(System.getenv("adb") + " shell rm /data/local/tmp/unit_extra_data.xml")
        File("unit_extra_data.xml").delete()
    }

}