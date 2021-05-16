package scripts

import io.OpenFileDialog
import org.w3c.dom.Document
import java.io.ByteArrayInputStream
import java.io.File
import java.lang.IllegalStateException
import java.nio.file.Files
import javax.swing.filechooser.FileNameExtensionFilter
import javax.xml.parsers.DocumentBuilderFactory


class XmlCompare : Executable {
    override fun entryPoint() {
        val firstXmlPath = OpenFileDialog(
            title = "Please select the first XML",
            filter = FileNameExtensionFilter("First XML", "xml"),
            isDir = false
        ).open()
        val secondXmlPath = OpenFileDialog(
            title = "Please select the second XML",
            filter = FileNameExtensionFilter("Second XML", "xml"),
            isDir = false
        ).open()
        val lazyError = { throw IllegalStateException("You need to select a path for xml") }
        requireNotNull(firstXmlPath, lazyError)
        requireNotNull(secondXmlPath, lazyError)
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc: Document = builder.parse(File(firstXmlPath).readText(Charsets.UTF_8))
        doc.toString()
    }
}