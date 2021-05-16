package scripts

import io.OpenFileDialog
import org.w3c.dom.NodeList
import utils.ConsoleColors
import utils.colorPrint
import java.io.*
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.Transformer
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathFactory
import javax.xml.transform.stream.StreamResult

import javax.xml.transform.dom.DOMSource

import javax.xml.transform.TransformerFactory
import kotlin.system.exitProcess


class PushAppAssets(private val setupDB: Boolean) : Executable {
    private var contentDirectory: String? = null

    override fun entryPoint() {
        contentDirectory = OpenFileDialog("Select Content Directory", true, null).open()
        if (contentDirectory.isNullOrBlank()) {
            exitProcess(0)
        }

        removeAssetsFromInternalStorage()
        removeAssetsFromTempDirectory()
        pushAssetsToTempDirectory()
        copyAssetsToInternalStorage()
        removeAssetsFromTempDirectory()

        if (setupDB) {
            setShouldSetupDbInSharedPreferences()
        }

        colorPrint("Done!", ConsoleColors.BLUE_BOLD)
    }

    private fun removeAssetsFromTempDirectory() {
        colorPrint("Removing assets from temp directory...", ConsoleColors.RED)
        runCommand(System.getenv("adb") + " shell rm -rf /data/local/tmp/assets")
    }

    private fun removeAssetsFromInternalStorage() {
        colorPrint("Removing assets from internal storage...", ConsoleColors.RED)
        runCommand(System.getenv("adb") +
                " shell run-as org.kcis.savadd.child_dev_fa rm -rf files/assets")
    }

    private fun pushAssetsToTempDirectory() {
        colorPrint("Pushing assets to temp directory...", ConsoleColors.GREEN_BOLD)
        runCommand(System.getenv("adb") + " push -p $contentDirectory /data/local/tmp/assets")
    }

    private fun copyAssetsToInternalStorage() {
        colorPrint("Copying assets from temp directory to internal storage...", ConsoleColors.GREEN_BOLD)
        runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa mkdir -p files")
        runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                "cp -r /data/local/tmp/assets files/assets")
    }

    private fun setShouldSetupDbInSharedPreferences() {
        colorPrint("Manipulating shared preferences...", ConsoleColors.GREEN_BOLD)
        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val xformer: Transformer = TransformerFactory.newInstance().newTransformer()

        runCommand(
            System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                    "cp -r shared_prefs/unit_extra_data.xml /sdcard/unit_extra_data.xml"
        )
        runCommand(System.getenv("adb") + " pull /sdcard/unit_extra_data.xml unit_extra_data.xml")
        runCommand(System.getenv("adb") + " shell rm /sdcard/unit_extra_data.xml")

        val preferencesFile = File("unit_extra_data.xml")
        var document = documentBuilder.newDocument()
        if (!preferencesFile.exists()) {
            val root = document.createElement("map")
            document.appendChild(root)
        } else {
            document = documentBuilder.parse(preferencesFile)
        }

        val xpath = XPathFactory.newInstance().newXPath()
        val nodes = xpath.evaluate("//*[contains(@name, 'should_update_units_in_db')]",
            document, XPathConstants.NODESET) as NodeList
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

        runCommand(System.getenv("adb") + " push -p unit_extra_data.xml /data/local/tmp")
        runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa mkdir -p shared_prefs")
        runCommand(System.getenv("adb") + " shell run-as org.kcis.savadd.child_dev_fa " +
                "cp -r /data/local/tmp/unit_extra_data.xml shared_prefs/unit_extra_data.xml")
        File("unit_extra_data.xml").delete()
    }

    private fun runCommand(command: String) {
        val process = ProcessBuilder(command.split(" ")).start()
        process.waitFor()
    }
}