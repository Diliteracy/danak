import java.io.File
import java.io.FileNotFoundException
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.jvm.Throws

fun readInts() = readLine()!!.split(' ').map { it.toInt() }

fun main() {
    val pathToCSV = openFileDialog("Please select CSV", isDir = false,
        FileNameExtensionFilter("CSV FILES", "csv"))
    val pathToText = openFileDialog("Please select TEXT", isDir = false,
        FileNameExtensionFilter("TEXT FILES", "txt"))

    val maker = UnitsXmlLineMaker(File(pathToCSV!!).readLines())
    while (true) {
        val (beginIndex, endIndex) = readInts()
        val textLines = File(pathToText!!)
            .readLines()
            .subList(beginIndex - 1, endIndex - 1)

        textLines.forEach { println(maker.makeLine(it)) }

    }
}

class UnitsXmlLineMaker(private val csvLines: List<String>) {
    fun makeLine(line: String): String {
        return try{
         line.split('،')
            .filter(String::isNotEmpty)
            .map(String::trim)
            .joinToString(separator = ",") { replaceEquivalent("fc_$it") }}
        catch (e:Exception){
            return e.toString()
        }
    }

    private fun replaceEquivalent(word: String):String {
        return try {
             csvLines
                .filter { it.split(",")[0] == word }
                .map { it.split(",")[3] }
                .map { "fc_n_$it" }
                .first()
        } catch (e: Exception) {
            println(word + e)
            throw e
        }
    }

}

@Throws(FileNotFoundException::class)
private fun openFileDialog(title: String, isDir: Boolean, filter: FileNameExtensionFilter?): String? {
    with(JFileChooser()) {
        currentDirectory = File(".")
        dialogTitle = title
        fileSelectionMode = when (isDir) {
            true -> JFileChooser.DIRECTORIES_ONLY
            false -> JFileChooser.FILES_ONLY
        }
        fileFilter = filter
        isAcceptAllFileFilterUsed = false
        return when (JFileChooser.APPROVE_OPTION) {
            showOpenDialog(null) -> selectedFile.toString()
            else -> null
        }
    }

}