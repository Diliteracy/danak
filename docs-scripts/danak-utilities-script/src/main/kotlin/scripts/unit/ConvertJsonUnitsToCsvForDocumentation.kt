package scripts.unit

import io.OpenFileDialog
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import scripts.Executable
import scripts.unit.model.UnitModel
import utils.ConsoleColors
import utils.WordUtils
import utils.colorPrint
import java.io.BufferedWriter
import java.io.File
import java.nio.file.Paths
import javax.swing.filechooser.FileNameExtensionFilter

class ConvertJsonUnitsToCsvForDocumentation(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        colorPrint("Loading units from $unitsDirectory", ConsoleColors.BLUE_BOLD)
        reloadAllUnits()

        val csvFileDirectory = OpenFileDialog().open(
            "Select a directory to store csv file.",
            true,
            null
        )
        if (csvFileDirectory.isNullOrBlank()) {
            colorPrint("Please select a directory to store csv file.", ConsoleColors.RED)
            return
        }

        val writer = File(csvFileDirectory, "units_documentation.csv").bufferedWriter()
        val csvPrinter = CSVPrinter(writer, CSVFormat.DEFAULT
            .withHeader(
                "آی‌دی",
                "نام",
                "دسته‌بندی",
                "نوع",
                "آموزگار",
                "کلمات",
                "توضیحات"
            ))

        allUnits.forEach { unit ->
            csvPrinter.printRecord(
                unit.id,
                unit.target,
                "",
                "",
                getPresenter(unit),
                getWords(unit),
                ""
            )
        }
        csvPrinter.flush()
        csvPrinter.close()

        colorPrint("Done!", ConsoleColors.GREEN_BOLD)
    }

    private fun getPresenter(unit: UnitModel): String {
        if (unit.params.contains("presenterName")) {
            return when (unit.params.substringAfter("presenterName=")) {
                "sam" -> "سام"
                else -> "سارا"
            }
        } else {
            return "سارا"
        }
    }

    private fun getWords(unit: UnitModel): String {
        return WordUtils.extractWordOutOfLine(unit.params)
            .map {
                it.substringAfter("fc_n_")
            }
            .joinToString("، ")
    }

    private fun reloadAllUnits() {
        allUnits.clear()
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            allUnits.addAll(Json.decodeFromString(ListSerializer(UnitModel.serializer()), file.readText()))
        }
    }
}