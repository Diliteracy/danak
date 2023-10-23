package scripts.unit

import Ui
import io.FileRW
import io.OpenFileDialog
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.UnitModel
import java.awt.Color
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter

class GetUnitIconsFromCsv(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        Ui.println("Loading units from $unitsDirectory", Color.BLUE)
        reloadAllUnits()

        val csvFile = Ui.showOpenFileDialog(
            "Select a csv file.",
            false,
            FileNameExtensionFilter("CSV", "csv")
        )
        if (csvFile.isNullOrBlank()) {
            Ui.println("Please select a csv file.", Color.RED)
            return
        }
        val iconsDirectory = Ui.showOpenFileDialog(
            "Select a directory for storing icon files.",
            true,
            null
        )
        if (iconsDirectory.isNullOrBlank()) {
            Ui.println("Please select a directory for storing icon files.", Color.RED)
            return
        }
        val masterlistsIconsDirectory = Ui.showOpenFileDialog(
            "Select masterlists icons directory.",
            true,
            null
        )
        if (masterlistsIconsDirectory.isNullOrBlank()) {
            Ui.println("Please select masterlists icons directory.", Color.RED)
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
                        Ui.println("Unit icon not found: $unitId, ", Color.ORANGE)
                    }
                } else {
                    Ui.println("Unit not found: $unitId", Color.ORANGE)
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