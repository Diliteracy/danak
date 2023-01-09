package scripts.unit

import io.OpenFileDialog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.w3c.dom.Node.ELEMENT_NODE
import org.w3c.dom.NodeList
import scripts.Executable
import scripts.unit.model.ListModel
import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import java.util.*
import javax.swing.filechooser.FileNameExtensionFilter
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.xpath.XPathConstants
import javax.xml.xpath.XPathFactory

class ConvertXmlListToJsonList : Executable {
    override fun entryPoint() {
        val xmlFile = OpenFileDialog().open(
            "Select an xml file.",
            false,
            FileNameExtensionFilter("XML", "xml")
        )
        if (xmlFile.isNullOrBlank()) {
            colorPrint("Please select an xml file.", ConsoleColors.RED)
            return
        }
        val listDirectory = OpenFileDialog().open(
            "Select a directory for storing json file.",
            true,
            null
        )
        if (listDirectory.isNullOrBlank()) {
            colorPrint("Please select a directory for storing json file.", ConsoleColors.RED)
            return
        }
        colorPrint("Enter list file name: ", ConsoleColors.BLUE_BOLD)
        val listFileName = Scanner(System.`in`).nextLine()
        colorPrint("Enter list name: ", ConsoleColors.BLUE_BOLD)
        val listName = Scanner(System.`in`).nextLine()
        colorPrint("Enter presenter name: (Enter empty for using default presenter)", ConsoleColors.BLUE_BOLD)
        val presenterName = Scanner(System.`in`).nextLine()
        colorPrint("Enter list token: ", ConsoleColors.BLUE_BOLD)
        val token = Scanner(System.`in`).nextInt()
        colorPrint("Enter list order: ", ConsoleColors.BLUE_BOLD)
        val order = Scanner(System.`in`).nextInt()
        colorPrint("Enter list's session unit count: ", ConsoleColors.BLUE_BOLD)
        val sessionUnitCount = Scanner(System.`in`).nextInt()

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

        colorPrint("Done!", ConsoleColors.GREEN_BOLD)
    }
}