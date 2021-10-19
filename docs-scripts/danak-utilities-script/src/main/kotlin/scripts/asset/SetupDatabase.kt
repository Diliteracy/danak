package scripts.asset

import scripts.Executable
import utils.ConsoleColors
import utils.colorPrint

class SetupDatabase(val assetCommands: AssetCommands) : Executable {
    override fun entryPoint() {
        assetCommands.createTempFolder()
        assetCommands.setShouldSetupDbInSharedPreferences()

        colorPrint("Done!", ConsoleColors.BLUE_BOLD)
    }
}