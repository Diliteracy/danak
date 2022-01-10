package command

import kotlin.system.exitProcess

class MainCommandFactory : GenericCommandFactory() {
    fun initialize(): MainCommandFactory =
        MainCommandFactory().apply {
            addCommand("Quit \uD83D\uDC4B") { exitProcess(0) }
            addCommand("Word Menu \uD83D\uDD24") { WordCommandFactory().initialize() }
            addCommand("Asset Menu \uD83D\uDDBC") { AssetCommandFactory().initialize() }
            addCommand("QA Menu \u2705") { QaCommandFactory().initialize() }
            addCommand("Unit Menu \uD83D\uDCC3") { UnitCommandFactory().initialize() }
            setupCommandMenu {
                showCommandsList("Main Menu")
            }
        }
}