package command

import io.getUnitsDirectory
import scripts.unit.AddNewUnits
import scripts.unit.ConvertJsonUnitsToCsv
import scripts.unit.ConvertXmlListToJsonList
import scripts.unit.UpdateListFromCsv

class UnitCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): UnitCommandFactory {
        val unitsDirectory = getUnitsDirectory()
        return UnitCommandFactory().apply {
            addCommand(BackCommand) { }
            addCommand("Add New Units") {
                execute(AddNewUnits(unitsDirectory))
            }
            addCommand("Update List From CSV") {
                execute(UpdateListFromCsv(unitsDirectory))
            }
            addCommand("Convert XML List To JSON") {
                execute(ConvertXmlListToJsonList())
            }
            addCommand("Convert Json Units To CSV") {
                execute(ConvertJsonUnitsToCsv(unitsDirectory))
            }
            setupCommandMenu {
                showCommandsList("Unit Menu")
            }
        }
    }
}