package scripts.unit

import Ui
import io.OpenFileDialog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.w3c.dom.Node.ELEMENT_NODE
import org.w3c.dom.NodeList
import scripts.Executable
import scripts.unit.model.ListModel
import java.awt.Color
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathFactory

class ConvertXmlListToJsonList : Executable {
    override fun entryPoint() {
        val xmlFile = Ui.showOpenFileDialog(
            "Select an xml file.",
            false,
            FileNameExtensionFilter("XML", "xml")
        )
        if (xmlFile.isNullOrBlank()) {
            Ui.println("Please select an xml file.", Color.RED)
            return
        }
        val listDirectory = Ui.showOpenFileDialog(
            "Select a directory for storing json file.",
            true,
            null
        )
        if (listDirectory.isNullOrBlank()) {
            Ui.println("Please select a directory for storing json file.", Color.RED)
            return
        }
        val dialogTitle = "Convert xml list to json list"
        val listFileName = Ui.showInputDialog(dialogTitle, "Enter list file name") as String
        val listName = Ui.showInputDialog(dialogTitle, "Enter list name") as String
        val presenterName =
            Ui.showInputDialog(dialogTitle, "Enter presenter name (Enter empty for using default presenter)") as String
        val token = Ui.showInputDialog(dialogTitle, "Enter list token") as Int
        val order = Ui.showInputDialog(dialogTitle, "Enter list order") as Int
        val sessionUnitCount = Ui.showInputDialog(dialogTitle, "Enter list's session unit count") as Int

        val documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        val document = documentBuilder.parse(File(xmlFile))
        document.getDocumentElement().normalize()

        val xpath = XPathFactory.newInstance().newXPath()
        val nodes = xpath.compile("/content/level").evaluate(
            document.documentElement, XPathConstants.NODESET
        ) as NodeList

        val level = mutableListOf<List<String>>()
        var units = mutableListOf<String>()

        for (i in 0..nodes.length) {
            val node = nodes.item(i)
            if (node == null)
                continue
            val children = node.childNodes
            for (j in 0..children.length) {
                if (children.item(j) != null && children.item(j).nodeType == ELEMENT_NODE) {
                    val unitId = children.item(j).attributes.getNamedItem("id").nodeValue.substring(0, 3)
                    units.add(unitId)
                }
            }
            level.add(units)
            units = mutableListOf()
        }

        val list = ListModel(listName, presenterName, token, order, sessionUnitCount, level)

        val json = Json {
            prettyPrint = true
        }.encodeToString(list)
        File(listDirectory, listFileName + ".json").bufferedWriter().use { out ->
            out.write(json)
        }

        Ui.println("Done!", Color.GREEN)
    }
}