package command

import java.util.*
import kotlin.system.exitProcess

class MainCommandFactory : GenericCommandFactory() {
    fun initialize(): MainCommandFactory =
        MainCommandFactory().apply {
            addCommand(0) { exitProcess(0) }
            addCommand(1) { wordCommands() }
            addCommand(2) { assetCommands() }

        }

    private fun wordCommands() {
        val command = WordCommandFactory().initialize()
        command.setupCommandMenu {
            command.listCommands(
                "Word Menu",
                listOf(
                    "UnitsXmlLineMaker",
                    "UnitsXmlMaker",
                    "WordChecker",
                    "WordReplacer",
                    "KCISFcLetCreator"
                ), false
            )
        }
    }


    private fun assetCommands() {
        val command = AssetCommandFactory().initialize()
        command.setupCommandMenu {
            command.listCommands(
                "Assets Menu",
                listOf(
                    "Push All Assets",
                    "Setup Database",
                    "Push All Assets + Setup Database",
                    "Push A Directory",
                    "Update Lists",
                    "Create Thumbnail"
                ), false
            )
        }
    }

}