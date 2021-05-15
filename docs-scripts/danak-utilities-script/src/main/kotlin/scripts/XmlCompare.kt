package scripts

import io.OpenFileDialog
import javax.swing.filechooser.FileNameExtensionFilter

class XmlCompare : Executable {
    override fun entryPoint() {
        val firstXmlPath = OpenFileDialog(
            title = "Please select the first XML",
            filter = FileNameExtensionFilter("First XML", ".xml"),
            isDir = false
        ).open()
        val secondXmlPath = OpenFileDialog(
            title = "Please select the second XML",
            filter = FileNameExtensionFilter("Second XML", ".xml"),
            isDir = false
        ).open()
    }
}