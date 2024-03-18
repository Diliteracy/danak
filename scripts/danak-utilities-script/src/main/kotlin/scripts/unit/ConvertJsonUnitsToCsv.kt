package scripts.unit

import Ui
import io.OpenFileDialog
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import scripts.Executable
import scripts.unit.model.UnitModel
import java.awt.Color
import java.io.File

class ConvertJsonUnitsToCsv(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        Ui.println("Loading units from $unitsDirectory", Color.BLUE)
        reloadAllUnits()

        val csvFileDirectory = Ui.showOpenFileDialog(
            "Select a directory to store csv file.",
            true,
            null
        )
        if (csvFileDirectory.isNullOrBlank()) {
            Ui.println("Please select a directory to store csv file.", Color.RED)
            return
        }

        val writer = File(csvFileDirectory, "units.csv").bufferedWriter()
        val csvPrinter = CSVPrinter(writer, CSVFormat.DEFAULT
            .withHeader(
                "id",
                "target",
                "config",
                "params",
                "targetDuration",
                "passThreshold",
                "lang",
                "icon",
                "awardStar",
                "showBack",
                "catAudio",
                "ubIndex"
            ))

        allUnits.forEach { unit ->
            csvPrinter.printRecord(
                unit.id,
                unit.target,
                unit.config,
                unit.params,
                unit.targetDuration,
                unit.passThreshold,
                unit.lang,
                unit.icon,
                unit.awardStar,
                unit.showBack,
                unit.catAudio,
                unit.ubIndex
            )
        }
        csvPrinter.flush()
        csvPrinter.close()

        Ui.println("Done!", Color.GREEN)
    }

    private fun reloadAllUnits() {
        allUnits.clear()
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            allUnits.addAll(Json.decodeFromString(ListSerializer(UnitModel.serializer()), file.readText()))
        }
    }
}