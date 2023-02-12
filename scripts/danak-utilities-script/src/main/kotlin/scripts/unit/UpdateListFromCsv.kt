package scripts.unit

import io.FileRW
import io.OpenFileDialog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.ListModel
import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import java.util.*
import javax.swing.filechooser.FileNameExtensionFilter

class UpdateListFromCsv(private val unitsDirectory: String) : Executable {
    private val units = mutableListOf<String>()

    override fun entryPoint() {
        val csvFile = OpenFileDialog().open(
            "Select a csv file.",
            false,
            FileNameExtensionFilter("CSV", "csv")
        )
        if (csvFile.isNullOrBlank()) {
            colorPrint("Please select a csv file.", ConsoleColors.RED)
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

        loadUnits()

        val level = mutableListOf<List<String>>()
        var units = mutableListOf<String>()
        var counter = 0
        FileRW(csvFile).readFileAsLines().forEach { row ->
            val columns = row.split(",")
            if (!columns[0].isBlank()) {
                val unitId = columns[0].substring(0, 3)
                if (isUnitAvailable(unitId)) {
                    if (counter > sessionUnitCount * 7 - 1) {
                        counter = 0
                        level.add(units)
                        units = mutableListOf()
                    }
                    units.add(unitId)
                    counter += 1
                } else {
                    colorPrint("Unit not found: $unitId", ConsoleColors.YELLOW)
                }
            }
        }

        level.add(units)

        val list = ListModel(listName, presenterName, token, order, sessionUnitCount, level)

        val json = Json {
            prettyPrint = true
        }.encodeToString(list)
        File(listDirectory, listFileName + ".json").bufferedWriter().use { out ->
            out.write(json)
        }

        colorPrint("Done!", ConsoleColors.GREEN_BOLD)
    }

    private fun loadUnits() {
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            file.readLines().forEach {
                if (it.contains("id")) {
                    val unitId = "\"id\": \"(.*)\",".toRegex().find(it)?.groups?.get(1)?.value
                    if (unitId != null) {
                        units.add(unitId)
                    }
                }
            }
        }
    }

    private fun isUnitAvailable(unitId: String): Boolean {
        return units.contains(unitId)
    }
}