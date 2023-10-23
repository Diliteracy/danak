package command

import io.getUnitsDirectory
import scripts.unit.*

class UnitCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): UnitCommandFactory {
        val unitsDirectory = getUnitsDirectory()
        return UnitCommandFactory().apply {
            addCommand(backCommand) { }
            addCommand("Add New Units") {
                execute(AddNewUnits(unitsDirectory))
            }
            addCommand("Update List From CSV") {
                execute(UpdateListFromCsv(unitsDirectory))
            }
            addCommand("Check Duplicate Units") {
                execute(CheckDuplicateUnits(unitsDirectory))
            }
            addCommand("Convert XML List To JSON") {
                execute(ConvertXmlListToJsonList())
            }
            addCommand("Convert Json Units To CSV") {
                execute(ConvertJsonUnitsToCsv(unitsDirectory))
            }
            addCommand("Get Unit Icons From CSV") {
                execute(GetUnitIconsFromCsv(unitsDirectory))
            }
            addCommand("Convert Json Units To CSV For Documentation") {
                execute(ConvertJsonUnitsToCsvForDocumentation(unitsDirectory))
            }
            setupCommandMenu {
                showCommandsList("Unit Menu")
            }
        }
    }
}