package scripts.unit

import io.OpenFileDialog
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.UnitModel
import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import javax.swing.filechooser.FileNameExtensionFilter

class AddNewUnits(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        colorPrint("Loading units from $unitsDirectory", ConsoleColors.BLUE_BOLD)
        reloadAllUnits()

        val jsonFile = OpenFileDialog().open(
            "Select a json file.",
            false,
            FileNameExtensionFilter("JSON", "json")
        )
        if (jsonFile.isNullOrBlank()) {
            colorPrint("Please select a Json file.", ConsoleColors.RED)
            return
        }

        val newUnits = Json.decodeFromString(ListSerializer(UnitModel.serializer()), File(jsonFile).readText())
        newUnits.forEach {
            if (!isUnitDuplicate(it)) {
                val newId = generateNewId()
                addNewUnitToJsonFile(it.copy(id = newId))
                colorPrint("New unit added to ${it.target}.json with the id $newId", ConsoleColors.GREEN_BOLD)
                reloadAllUnits()
            } else {
                colorPrint("Duplicate unit detected. ${it.id} ignored.", ConsoleColors.RED)
            }
        }
    }

    private fun reloadAllUnits() {
        allUnits.clear()
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            allUnits.addAll(Json.decodeFromString(ListSerializer(UnitModel.serializer()), file.readText()))
        }
    }

    private fun addNewUnitToJsonFile(newUnit: UnitModel) {
        var unitsFile = File(unitsDirectory).canonicalFile.walk().find {
            it.isFile && it.name.equals(newUnit.target + ".json")
        }
        if (unitsFile == null) {
            unitsFile = File(unitsDirectory, newUnit.target + ".json")
            unitsFile.bufferedWriter().use { out ->
                out.write("[]")
            }
        }

        val units = Json.decodeFromString(ListSerializer(UnitModel.serializer()), unitsFile.readText()).toMutableList()
        units.add(newUnit)

        val json = Json {
            prettyPrint = true
        }.encodeToString(units)
        unitsFile.bufferedWriter().use { out ->
            out.write(json)
        }
    }

    private fun generateNewId(): String {
        val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        val id = (1..3)
            .map { allowedChars.random() }
            .joinToString("")
        if (isIdAvailable(id))
            return id
        return generateNewId()
    }

    private fun isIdAvailable(id: String): Boolean {
        if (allUnits.find {
                it.id == id
            } != null)
            return false
        return true
    }

    private fun isUnitDuplicate(unit: UnitModel): Boolean {
        if (allUnits.find {
                it.target == unit.target && it.params == unit.params && it.config == unit.config
            } == null)
            return false
        return true
    }
}