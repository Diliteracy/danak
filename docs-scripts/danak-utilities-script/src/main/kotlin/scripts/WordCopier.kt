package scripts

import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.util.*
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

class WordCopier:Executable {
    private val OC_LITERACY_GEN = "/src/app/src/main/content/oc-literacy-gen/"
    private var imageFolder: File? = null
    private var literacyGenFolder: File? = null
    private var wordComponents: File? = null
    private var unitName: String? = null
   override fun entryPoint(){
       try {
           val pathToMain = openFileDialog("Please select your Danak folder", true, null)
               ?: throw NullPointerException()
           checkPathAndRetrieveFiles(pathToMain)
           unitName = checkAndRetrieveUnitName()
           val pathToText = openFileDialog(
               "Please select csv", false,
               FileNameExtensionFilter("CSV FILES", "csv", "csv")
           ) ?: throw NullPointerException()
           Files.lines(Paths.get(pathToText)).forEach { line: String ->
               try {
                   val lineSeparated = line.split(",".toRegex()).toTypedArray()
                   val wordId = lineSeparated[0]
                   val wordText = lineSeparated[3]
                   val wordIdSpaceRemoved = wordText.replace(' ', '_').replace('\u200C', '_')
                   copyImageIfExist(wordId, wordIdSpaceRemoved)
                   copyRegSound(wordId, wordIdSpaceRemoved)
                   //                    copyLetSound(wordId, wordIdSpaceRemoved);
                   //                    copyLetETPA(wordId, wordIdSpaceRemoved);
                   appendToWordComponents(wordIdSpaceRemoved, wordText, unitName)
                   print(ConsoleColors.GREEN_BOLD)
                   //                    System.out.println("FINISHED");
                   print(ConsoleColors.RESET)
               } catch (e: Exception) {
                   handleException(e)
               }
           }
       } catch (e: Exception) {
           handleException(e)
       }
   }

    @Throws(IOException::class)
    private fun appendToWordComponents(wordTextSpaceRemoved: String, wordText: String, unitName: String?) {
        val textToWrite = String.format("<word id=\"fc_%s_%s\">%s</word>\n", unitName, wordTextSpaceRemoved, wordText)
        Files.write(Paths.get(wordComponents!!.path), textToWrite.toByteArray(), StandardOpenOption.APPEND)
    }

    @Throws(IOException::class)
    private fun copyLetETPA(wordId: String, wordText: String) {
        val sourceFile = File(literacyGenFolder!!.path, String.format("%s.etpa", wordId.replace("fc_", "fc_let_")))
        val desFile = File(
            literacyGenFolder!!.path,
            "fc_let_" + unitName + "_" + wordText + ".etpa"
        )
        if (sourceFile.exists()) Files.copy(
            Paths.get(sourceFile.path),
            Paths.get(desFile.path),
            StandardCopyOption.REPLACE_EXISTING
        ) else printFileNotFound(sourceFile.name)
    }

    private fun printFileNotFound(fileName: String) {
        print("The file '")
        print(ConsoleColors.MAGENTA_BOLD)
        print(fileName)
        print(ConsoleColors.RESET)
        print("' not found... skipping...\n")
    }

    @Throws(IOException::class)
    private fun copyLetSound(wordId: String, wordText: String) {
        val sourceFile = File(literacyGenFolder!!.path, String.format("%s.m4a", wordId.replace("fc_", "fc_let_")))
        val desFile = File(
            literacyGenFolder!!.path,
            "fc_let_" + unitName + "_" + wordText + ".m4a"
        )
        if (sourceFile.exists()) Files.copy(
            Paths.get(sourceFile.path),
            Paths.get(desFile.path),
            StandardCopyOption.REPLACE_EXISTING
        ) else printFileNotFound(sourceFile.name)
    }

    @Throws(IOException::class)
    private fun copyRegSound(wordId: String, wordText: String) {
        val sourceFile = File(literacyGenFolder!!.path, String.format("%s.m4a", wordId))
        val desFile = File(
            literacyGenFolder!!.path,
            "fc_" + unitName + "_" + wordText + ".m4a"
        )
        if (sourceFile.exists()) Files.copy(
            Paths.get(sourceFile.path),
            Paths.get(desFile.path),
            StandardCopyOption.REPLACE_EXISTING
        ) else printFileNotFound(sourceFile.name)
    }

    @Throws(IOException::class)
    private fun copyImageIfExist(wordId: String, wordText: String) {
        val sourceFile = File(imageFolder!!.path, String.format("%s.png", wordId))
        val desFile = File(
            imageFolder!!.path,
            "fc_" + unitName + "_" + wordText + ".png"
        )
        if (sourceFile.exists()) Files.copy(
            Paths.get(sourceFile.path),
            Paths.get(desFile.path),
            StandardCopyOption.REPLACE_EXISTING
        )
    }

    private fun handleException(e: Exception) {
        System.err.println("there was an error!!!")
        System.err.println("Please restart...")
    }

    @Throws(Exception::class)
    private fun checkAndRetrieveUnitName(): String {
        print("Please enter your unit's name")
        print(ConsoleColors.YELLOW_UNDERLINED)
        print("(like makesylword)")
        print(ConsoleColors.RESET)
        println(":\t")
        val scanner = Scanner(System.`in`)
        val unitName = scanner.next()
        print(ConsoleColors.BLUE_BOLD)
        println("Checking if the input is right...")
        print(ConsoleColors.RESET)
        if (unitName.isEmpty()) throw Exception()
        print(ConsoleColors.GREEN_BOLD)
        println("OK")
        print(ConsoleColors.RESET)
        return unitName
    }

    @Throws(FileNotFoundException::class)
    private fun checkPathAndRetrieveFiles(pathToMain: String) {
        print(ConsoleColors.BLUE_BOLD)
        println("Checking if the path is right...")
        print(ConsoleColors.RESET)
        imageFolder = makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "img/shared_3", pathToMain))
        literacyGenFolder = makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa", pathToMain))
        wordComponents =
            makeFileIfExists(String.format("%s" + OC_LITERACY_GEN + "local/fa/wordcomponents.xml", pathToMain))
        print(ConsoleColors.GREEN_BOLD)
        println("OK")
        print(ConsoleColors.RESET)
    }

    @Throws(FileNotFoundException::class)
    private fun makeFileIfExists(path: String): File {
        val file = File(path)
        if (file.exists()) return file
        throw FileNotFoundException()
    }

    private fun openFileDialog(title: String, isDirectory: Boolean, filter: FileNameExtensionFilter?): String? {
        val chooser = JFileChooser()
        chooser.currentDirectory = File(".")
        chooser.dialogTitle = title
        chooser.fileSelectionMode = if (isDirectory) JFileChooser.DIRECTORIES_ONLY else JFileChooser.FILES_ONLY
        if (filter != null) chooser.fileFilter = filter
        chooser.isAcceptAllFileFilterUsed = false
        return if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            chooser.selectedFile.toString()
        } else {
            null
        }
    }
}