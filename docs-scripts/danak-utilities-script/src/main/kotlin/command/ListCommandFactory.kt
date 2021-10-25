package command

import io.getUnitsDirectory
import scripts.list.UpdateStudyList

class ListCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): ListCommandFactory {
        val unitsDirectory = getUnitsDirectory()
        return ListCommandFactory().apply {
            addCommand(BackCommand) { }
            addCommand("Update List From CSV") {
                execute(UpdateStudyList(unitsDirectory))
            }
            setupCommandMenu {
                showCommandsList("List Menu")
            }
        }
    }
}