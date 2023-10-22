package scripts.asset

import Ui
import org.w3c.dom.NodeList
import utils.SystemUtils
import java.awt.Color
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.Transformer
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathFactory

class AssetCommands(val contentDirectory: String) {
    private val packageName = "org.kcis.savadd.child_dev_fa"
    private val tempFilePath = "/sdcard/Android/data/$packageName"

    fun createTempFolder() {
        SystemUtils.runCommand("adb shell mkdir $tempFilePath")
    }

    fun removeAssetsFromTempDirectory() {
        Ui.println("Removing assets from temp directory...", Color.RED)
        SystemUtils.runCommand("adb shell rm -rf $tempFilePath")
    }

    fun removeAssetsFromInternalStorage(directoryToBeRemoved: String? = null) {
        Ui.println("Removing assets from internal storage...", Color.RED)
        if (directoryToBeRemoved.isNullOrBlank())
            SystemUtils.runCommand("adb shell run-as $packageName rm -rf files/assets")
        else
            SystemUtils.runCommand("adb shell run-as $packageName rm -rf files/assets/$directoryToBeRemoved")
    }

    fun pushAssetsToTempDirectory(directoryToBePushed: String? = null) {
        Ui.println("Pushing assets to temp directory...", Color.GREEN)
        if (directoryToBePushed.isNullOrBlank())
            SystemUtils.runCommand("adb push -p $contentDirectory $tempFilePath/assets")
        else
            SystemUtils.runCommand(
                "adb push -p $contentDirectory$directoryToBePushed $tempFilePath/assets/$directoryToBePushed")
    }

    fun copyAssetsToInternalStorage(directoryToBeCopied: String? = null) {
        Ui.println("Copying assets from temp directory to internal storage...", Color.GREEN)
        SystemUtils.runCommand("adb shell run-as $packageName mkdir -p files")
        if (directoryToBeCopied.isNullOrBlank())
            SystemUtils.runCommand("adb shell run-as $packageName cp -r $tempFilePath/assets files/assets")
        else
            SystemUtils.runCommand("adb shell run-as $packageName " +
                    "cp -r $tempFilePath/assets/$directoryToBeCopied files/assets/$directoryToBeCopied")
    }

    fun setShouldSetupDbInSharedPreferences() {
        Ui.println("Manipulating shared preferences...", Color.GREEN)
        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val xformer: Transformer = TransformerFactory.newInstance().newTransformer()

        SystemUtils.runCommand(
            "adb shell run-as $packageName cp -r shared_prefs/unit_extra_data.xml $tempFilePath/unit_extra_data.xml")
        SystemUtils.runCommand("adb pull $tempFilePath/unit_extra_data.xml unit_extra_data.xml")
        SystemUtils.runCommand("adb shell rm $tempFilePath/unit_extra_data.xml")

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

        SystemUtils.runCommand("adb push -p unit_extra_data.xml $tempFilePath")
        SystemUtils.runCommand("adb shell run-as $packageName mkdir -p shared_prefs")
        SystemUtils.runCommand(
            "adb shell run-as $packageName cp -r $tempFilePath/unit_extra_data.xml shared_prefs/unit_extra_data.xml")
        SystemUtils.runCommand("adb shell rm -rf $tempFilePath")
        File("unit_extra_data.xml").delete()
    }
}