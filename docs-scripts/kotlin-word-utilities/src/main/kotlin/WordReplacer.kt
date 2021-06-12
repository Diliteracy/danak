import java.io.BufferedWriter
import java.io.File
import java.io.FileNotFoundException
import java.util.regex.Pattern
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.jvm.Throws

fun main() {
    val pathToUnitsXML = openFileDialog("Please select Units.xml",
        FileNameExtensionFilter("XML FILES", "xml"))
    val pathToCSV = openFileDialog("Please select CSV",
        FileNameExtensionFilter("CSV FILES", "csv"))
    val xmlContent: String = readFileDirectlyAsText(pathToUnitsXML!!)
    val words = getWordsOutOfString(xmlContent)
    val pairs: HashMap<String, String> = HashMap()
    for ((index, word) in words
        .withIndex()) {
        val filter = File(pathToCSV!!)
            .readLines()
            .filter { it.split(",")[0] == word }
            .map { word to it.split(",")[3].replace(' ', '_').replace('\u200C', '_') }
        when {
            filter.size >= 2 -> println("conflict --> ${filter[0]} , ${filter[1]}")
            filter.isNullOrEmpty() -> println("$word not found")
            else -> pairs[filter[0].first] = filter[0].second
        }
    }
    val linesToWrite: MutableList<String> = ArrayList()
    File(pathToUnitsXML)
        .readLines().forEach { line ->
            var newLine: String = line
            getWordsOutOfString(line).forEach { word ->
                if (pairs[word] != null)
                    newLine = newLine.replace(word, "fc_n_${pairs[word]}"!!)
            }
            linesToWrite.add(newLine)
        }
    File(pathToUnitsXML).bufferedWriter().use {
        linesToWrite.forEach(it::writeLn)
    }
//    for (line in File(pathToCSV!!).readLines()){
//        val lineSeparated = line.split(",")
//        val reg = line.split(",")[0]
//        val th = line.split(",")[0].replace("fc_", "fc_th_")
//        val wordText = "fc_n_${lineSeparated[3]}"
//        s = s.replace(reg,wordText)
//        s = s.replace(th,wordText)
//    }
//    File(pathToUnitsXML).writeText(s)
//    val words: MutableList<String> = ArrayList()
//    val xmlLines: MutableList<String> = ArrayList()
//    for (xmlLine in File(pathToUnitsXML!!).readLines()) {
//        extractWordOutOfLine(xmlLine).forEach(words::add)
//        xmlLines.add(xmlLine)
//    }
//    val pairs: HashMap<String, String> = HashMap()
//    words.forEach { s ->
//        for (line in File(pathToCSV!!).readLines()) {
//            val lineSeparated = line.split(",")
//            val th = line.split(",")[0].replace("fc_","fc_th_")
//            val wordText = "fc_n_${lineSeparated[3]}"
//            if (s == lineSeparated[0]) {
//                pairs[s] = wordText
//            }else if (s == th){
//                pairs[s] = wordText
//            }
//        }
//    }
//    val editedLines: MutableList<String> = ArrayList()
//    for (xmlLine in xmlLines) {
//        val wordsInLine = extractWordOutOfLine(xmlLine)
//        var tempLine = xmlLine
//        wordsInLine.forEach {
//            if (pairs[it] != null)
//                tempLine = tempLine.replace(it, pairs[it]!!)
//            else
//                editedLines.size
//
//        }
//        editedLines.add(tempLine)
//    }
//    File(pathToUnitsXML).bufferedWriter().use {
//        editedLines.forEach(it::writeLn)
//    }
}

private fun getWordsOutOfList(inp: List<String>): List<String> {
    val listResult = ArrayList<String>()
    inp.forEach { listResult.addAll(getWordsOutOfString(it)) }
    return listResult
}

private val regex = Regex("fc_[\\u0600-\\u065F\\u066A-\\u06EF\\u06FA-\\u06FF\\ \\u200C\\_]*")
private fun getWordsOutOfString(inp: String): List<String> {
    val listResult = ArrayList<String>()
    val matches = regex.findAll(inp)
    matches.iterator().forEach { listResult.add(it.value) }
    listResult.removeIf { t -> t == "fc_" || t == "fc_شیر_حیوان" || t == "fc_تو_داخل" }
    return listResult
}

fun BufferedWriter.writeLn(line: String) {
    this.write(line)
    this.newLine()
}

private fun extractWordOutOfLine(xmlLine: String): List<String> {
    val split = xmlLine.split("=")
    val result: MutableList<String> = ArrayList()
    for (part in split) {
        if (part.startsWith("fc_")) {
            val hit = part.indexOf("\"")
            if (hit != -1) {
                val onlyWordPart = part.substring(0, hit)
                val elementsWithComma = onlyWordPart.split(",", ";")
                result.addAll(elementsWithComma)
            }

        }
    }
    return result
}

private fun readFileDirectlyAsText(fileName: String): String = File(fileName).readText(Charsets.UTF_8)


private fun CharSequence.indicesOf(input: String): List<Int> =
    Regex(Pattern.quote(input)) // build regex
        .findAll(this)          // get the matches
        .map { it.range.first } // get the index
        .toCollection(mutableListOf()) // collect the result as list

@Throws(FileNotFoundException::class)
private fun openFileDialog(title: String, filter: FileNameExtensionFilter?): String? {
    with(JFileChooser()) {
        currentDirectory = File(".")
        dialogTitle = title
        fileSelectionMode = JFileChooser.FILES_ONLY
        fileFilter = filter!!
        isAcceptAllFileFilterUsed = false
        return when (JFileChooser.APPROVE_OPTION) {
            showOpenDialog(null) -> selectedFile.toString()
            else -> null
        }
    }

}


