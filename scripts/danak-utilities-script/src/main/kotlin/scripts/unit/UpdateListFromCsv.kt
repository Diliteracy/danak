package scripts.unit

import Ui
import io.FileRW
import io.OpenFileDialog
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.ListModel
import java.awt.Color
import java.io.File
import java.util.*
import javax.swing.JOptionPane
import javax.swing.filechooser.FileNameExtensionFilter


class UpdateListFromCsv(private val unitsDirectory: String) : Executable {
    private val units = mutableListOf<String>()

    override fun entryPoint() {
        val csvFile = Ui.showOpenFileDialog(
            "Select a csv file.",
            false,
            FileNameExtensionFilter("CSV", "csv")
        )
        if (csvFile.isNullOrBlank()) {
            Ui.println("Please select a csv file.", Color.RED)
            return
        }
        val listDirectory = Ui.showOpenFileDialog(
            "Select a directory for storing json file.",
            true,
            null
        )
        if (listDirectory.isNullOrBlank()) {
            Ui.println("Please select a directory for storing json file.", Color.RED)
            return
        }
        val dialogTitle = "Update list"
        val listFileName = Ui.showInputDialog(dialogTitle, "Enter list file name") as String
        val listName = Ui.showInputDialog(dialogTitle, "Enter list name") as String
        val presenterName =
            Ui.showInputDialog(dialogTitle, "Enter presenter name (Enter empty for using default presenter)") as String
        val token = (Ui.showInputDialog(dialogTitle, "Enter list token") as String).toInt()
        val order = (Ui.showInputDialog(dialogTitle, "Enter list order") as String).toInt()
        val sessionUnitCount = (Ui.showInputDialog(dialogTitle, "Enter list's session unit count") as String).toInt()

        loadUnits()

        val level = mutableListOf<List<String>>()
        var units = mutableListOf<String>()
        var counter = 0
        FileRW(csvFile).readFileAsLines().forEach { row ->
            val columns = row.split(",")
            if (columns[0].isNotBlank()) {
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
                    Ui.println("Unit not found: $unitId", Color.ORANGE)
                }
            }
        }

        level.add(units)

        val list = ListModel(listName, presenterName, token, order, sessionUnitCount, level)

        val json = Json {
            prettyPrint = true
        }.encodeToString(list)
        File(listDirectory, "$listFileName.json").bufferedWriter().use { out ->
            out.write(json)
        }

        Ui.println("Done!", Color.GREEN)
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