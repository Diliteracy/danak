import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Files
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter


fun main(args: Array<String>) {
    val pathToUnitsXML = openFileDialog("Please select Units.xml", isDir = false,
        FileNameExtensionFilter("XML FILES", "xml"))
    pathToSavadd = openFileDialog("Please select Savadd folder", isDir = true, filter = null)

//    val pathToCSV = openFileDialog("Please select CSV", isDir = false,
//        FileNameExtensionFilter("CSV FILES", "csv"))
//    val pathToSavadd = openFileDialog("Please select CSV", isDir = true,
//        FileNameExtensionFilter("CSV FILES", "csv"))
    val shouldPrintList: MutableList<String> = ArrayList()
    for ((lineNumber, xmlLine) in File(pathToUnitsXML!!).readLines().withIndex()) {
        val words: List<String> = extractWordOutOfLine(xmlLine)
        words.forEach {
            checkExistenceAndPrint(lineNumber + 1, it).forEach(shouldPrintList::add)
            checkWordComponents(it)
        }
    }
    shouldPrintList.distinct().forEach(::println)

}

private fun checkWordComponents(word: String) {
    val wordExistInFile = wordComponentsFile!!.readLines().flatMap(::extractWordOutOfLine).filter { it == word }
    if (wordExistInFile.isNullOrEmpty()) println("$word is not present in word component")
}

private fun checkExistenceAndPrint(lineNumber: Int, word: String): List<String> {
    val result: MutableList<String> = ArrayList()
    checkPathAndRetrieveFiles(pathToSavadd!!)
    if (word.startsWith("fc_n_")) {
        val imageFile = File(imageFolder!!.path, "$word.png")
        if (!imageFile.exists()) result.add("There was no image for $word")
        val m4aFile = File(literacyGenFolder!!.path, "$word.m4a")
        if (!m4aFile.exists()) result.add("There was no m4a for $word")
        val letWord = word.replace("fc_n_", "fc_let_n_")
        val letM4aFile = File(literacyGenFolder!!.path, "$letWord.m4a")
        if (!letM4aFile.exists()) result.add("There was no let m4a for $word")
        val letETPAFile = File(literacyGenFolder!!.path, "$letWord.etpa")
        if (!letETPAFile.exists()) result.add("There was no etpa for $word")
    } else {
        val m4aFile = File(literacyGenFolder!!.path, "$word.m4a")
        if (!m4aFile.exists()) result.add("There was no m4a for $word")
    }
    return result
}

private val OC_LITERACY_GEN = "/src/app/src/main/content/oc-literacy-gen/"
private var imageFolder: File? = null
private var literacyGenFolder: File? = null
private var wordComponentsFile: File? = null
private var pathToSavadd: String? = null

@Throws(FileNotFoundException::class)
private fun checkPathAndRetrieveFiles(pathToMain: String) {
    imageFolder =
        makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "img/shared_3", pathToMain))
    literacyGenFolder =
        makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa", pathToMain))
    wordComponentsFile =
        makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa/wordcomponents.xml", pathToMain))
}

@Throws(FileNotFoundException::class)
private fun makeFileIfExists(path: String): File {
    val file = File(path)
    if (file.exists()) return file
    throw FileNotFoundException()
}

private val regex = Regex("fc_n_[\\u0600-\\u065F\\u066A-\\u06EF\\u06FA-\\u06FF\\ \\u200C\\_]*")
private fun extractWordOutOfLine(inp: String): List<String> {
    val listResult = ArrayList<String>()
    val matches = regex.findAll(inp)
    matches.iterator().forEach { listResult.add(it.value) }
    listResult.removeIf { t -> t == "fc_" }
    return listResult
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