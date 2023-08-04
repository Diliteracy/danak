package scripts.unit

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.UnitModel
import utils.ConsoleColors
import utils.colorPrint
import java.io.File

class CheckDuplicateUnits(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        colorPrint("Loading units from $unitsDirectory", ConsoleColors.BLUE_BOLD)
        reloadAllUnits()

        val groupedUnits = allUnits.groupBy {
            listOf(it.target, it.params, it.config)
        }
        val duplicateUnits = groupedUnits.filter {
            it.value.size > 1
        }
        if (duplicateUnits.isEmpty()) {
            colorPrint("There are not any duplicate units!", ConsoleColors.GREEN_BOLD)
            return
        } else {
            colorPrint("Units below are duplicates:", ConsoleColors.YELLOW)
            duplicateUnits.forEach {
                it.value.forEach { unit ->
                    colorPrint("$unit", ConsoleColors.BLUE_BOLD)
                }
                println("-------------------------------")
            }
        }
    }

    private fun reloadAllUnits() {
        allUnits.clear()
        File(unitsDirectory).canonicalFile.walk().filter { it.isFile }.forEach { file ->
            allUnits.addAll(Json.decodeFromString(ListSerializer(UnitModel.serializer()), file.readText()))
        }
    }
}