package scripts.unit

import Ui
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import scripts.Executable
import scripts.unit.model.UnitModel
import java.awt.Color
import java.io.File

class CheckDuplicateUnits(private val unitsDirectory: String) : Executable {
    private val allUnits = mutableListOf<UnitModel>()

    override fun entryPoint() {
        Ui.println("Loading units from $unitsDirectory", Color.BLUE)
        reloadAllUnits()

        val groupedUnits = allUnits.groupBy {
            listOf(it.target, it.params, it.config)
        }
        val duplicateUnits = groupedUnits.filter {
            it.value.size > 1
        }
        if (duplicateUnits.isEmpty()) {
            Ui.println("There are not any duplicate units!", Color.GREEN)
            return
        } else {
            Ui.println("Units below are duplicates:", Color.ORANGE)
            duplicateUnits.forEach {
                it.value.forEach { unit ->
                    println("# $unit\n")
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