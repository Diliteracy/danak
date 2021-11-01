package command

import io.getUnitsDirectory
import scripts.list.ConvertXmlListToJsonList
import scripts.list.UpdateListFromCsv

class ListCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): ListCommandFactory {
        val unitsDirectory = getUnitsDirectory()
        return ListCommandFactory().apply {
            addCommand(BackCommand) { }
            addCommand("Update List From CSV") {
                execute(UpdateListFromCsv(unitsDirectory))
            }
            addCommand("Convert XML List To JSON") {
                execute(ConvertXmlListToJsonList())
            }
            setupCommandMenu {
                showCommandsList("List Menu")
            }
        }
    }
}