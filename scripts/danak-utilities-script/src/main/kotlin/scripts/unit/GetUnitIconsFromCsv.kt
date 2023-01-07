package scripts.unit

import io.FileRW
import io.OpenFileDialog
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.UnitModel
import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter

class GetUnitIconsFromCsv(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        colorPrint("Loading units from $unitsDirectory", ConsoleColors.BLUE_BOLD)
        reloadAllUnits()

        val csvFile = OpenFileDialog().open(
            "Select a csv file.",
            false,
            FileNameExtensionFilter("CSV", "csv")
        )
        if (csvFile.isNullOrBlank()) {
            colorPrint("Please select a csv file.", ConsoleColors.RED)
            return
        }
        val iconsDirectory = OpenFileDialog().open(
            "Select a directory for storing icon files.",
            true,
            null
        )
        if (iconsDirectory.isNullOrBlank()) {
            colorPrint("Please select a directory for storing icon files.", ConsoleColors.RED)
            return
        }
        val masterlistsIconsDirectory = OpenFileDialog().open(
            "Select masterlists icons directory.",
            true,
            null
        )
        if (masterlistsIconsDirectory.isNullOrBlank()) {
            colorPrint("Please select masterlists icons directory.", ConsoleColors.RED)
            return
        }
        FileRW(csvFile).readFileAsLines().forEach { row ->
            val columns = row.split(",")
            if (!columns[0].isBlank()) {
                val unitId = columns[0].substring(0, 3)
                if (isUnitAvailable(unitId)) {
                    val iconName = allUnits.find { it.id == unitId }?.icon
                    val iconFile = File(masterlistsIconsDirectory, "$iconName.png")
                    if (iconFile.exists()) {
                        iconFile.copyTo(File(iconsDirectory, "$iconName.png"), true)
                    } else {
                        colorPrint("Unit icon not found: $unitId, ", ConsoleColors.YELLOW)
                    }
                } else {
                    colorPrint("Unit not found: $unitId", ConsoleColors.YELLOW)
                }
            }
        }
    }

    private fun reloadAllUnits() {
        allUnits.clear()
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            allUnits.addAll(Json.decodeFromString(ListSerializer(UnitModel.serializer()), file.readText()))
        }
    }

    private fun isUnitAvailable(id: String): Boolean {
        if (allUnits.find {
                it.id == id
            } != null)
            return true
        return false
    }
}