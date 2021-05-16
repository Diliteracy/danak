import io.FileRW
import io.OpenFileDialog
import scripts.Executable
import scripts.XmlLineMaker
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter

class UnitsXmlLineMaker : Executable {
    fun readInts() = readLine()!!.split(' ').map { it.toInt() }

    override fun entryPoint() {
        val pathToCSV = OpenFileDialog(
            "Please select CSV", isDir = false,
            FileNameExtensionFilter("CSV FILES", "csv")
        ).open()
        val pathToText = OpenFileDialog(
            "Please select TEXT", isDir = false,
            FileNameExtensionFilter("TEXT FILES", "txt")
        ).open()

        val maker = XmlLineMaker(FileRW(pathToCSV!!).readFileAsLinesUsingReadLines())
        while (true) {
            val (beginIndex, endIndex) = readInts()
            val textLines = FileRW(pathToText!!).readFileAsLinesUsingReadLines()
                .subList(beginIndex - 1, endIndex - 1)
            textLines.forEach { println(maker.makeLine(it)) }

        }
    }



}