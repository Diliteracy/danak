import io.FileRW
import io.OpenFileDialog
import scripts.Executable
import scripts.XmlLineMaker
import javax.swing.filechooser.FileNameExtensionFilter

class UnitsXmlLineMaker : Executable {
    fun readInts() = readLine()!!.split(' ').map { it.toInt() }

    override fun entryPoint() {
        val pathToCSV = OpenFileDialog(

        ).checkAndOpen(OpenFileDialog.DefAddressEnum.CSV,            "Please select CSV", isDir = false,
            FileNameExtensionFilter("CSV FILES", "csv"))
        val pathToText = OpenFileDialog(

        ).open(            "Please select TEXT", isDir = false,
            FileNameExtensionFilter("TEXT FILES", "txt"))

        val maker = XmlLineMaker(FileRW(pathToCSV!!).readFileAsLines())
        while (true) {
            val (beginIndex, endIndex) = readInts()
            val textLines = FileRW(pathToText!!).readFileAsLines()
                .subList(beginIndex - 1, endIndex - 1)
            textLines.forEach { println(maker.makeLine(it)) }

        }
    }



}