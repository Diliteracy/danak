package command

import kotlin.system.exitProcess

class MainCommandFactory : GenericCommandFactory() {
    fun initialize(): MainCommandFactory =
        MainCommandFactory().apply {
            addCommand("Quit \uD83D\uDC4B") { exitProcess(0) }
            addCommand("Word Menu \uD83D\uDD24") { WordCommandFactory().initialize() }
            addCommand("Asset Menu \uD83D\uDDBC") { AssetCommandFactory().initialize() }
            setupCommandMenu {
                showCommandsList("Main Menu")
            }
        }
}