package scripts.word

import io.FileRW
import io.OpenFileDialog
import scripts.Executable
import utils.WordUtils
import java.io.File
import java.io.FileNotFoundException
import javax.swing.filechooser.FileNameExtensionFilter


class WordChecker : Executable {
    override fun entryPoint() {
        val pathToUnitsXML = OpenFileDialog(

        ).checkAndOpen(OpenFileDialog.DefAddressEnum.DANAK1, "Please select Units.xml", isDir = false,
                FileNameExtensionFilter("XML FILES", "xml"))
        pathToSavadd = OpenFileDialog().checkAndOpen(OpenFileDialog.DefAddressEnum.ROOT,"Please select Danak folder", isDir = true, filter = null)
        val shouldPrintList: MutableList<String> = ArrayList()
        for ((lineNumber, xmlLine) in FileRW(pathToUnitsXML!!).readFileAsLines().withIndex()) {
            val words: List<String> = WordUtils().extractWordOutOfLine(xmlLine)
            words.forEach {
                checkExistenceAndPrint(lineNumber + 1, it).forEach(shouldPrintList::add)
                checkWordComponents(it)
            }
        }
        shouldPrintList.distinct().forEach(::println)

    }

    private fun checkWordComponents(word: String) {
        val wordExistInFile = FileRW("").readFileAsLines(wordComponentsFile!!)
                .flatMap { WordUtils().extractWordOutOfLine(it) }.filter { it == word }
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
            if (!letETPAFile.exists()) result.add("There was no let etpa for $word")
            val sylWord = word.replace("fc_n_", "fc_syl_n_")
            val sylM4aFile = File(literacyGenFolder!!.path, "$sylWord.m4a")
            if (!sylM4aFile.exists()) result.add("There was no syl m4a for $word")
            val sylETPAFile = File(literacyGenFolder!!.path, "$sylWord.etpa")
            if (!sylETPAFile.exists()) result.add("There was no syl etpa for $word")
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
                FileRW("").makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "img/shared_3", pathToMain))
        literacyGenFolder =
                FileRW("").makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa", pathToMain))
        wordComponentsFile =
                FileRW("").makeFileIfExists(
                        String.format(
                                "%s" + OC_LITERACY_GEN + "local/fa/wordcomponents.xml",
                                pathToMain
                        )
                )
    }


}