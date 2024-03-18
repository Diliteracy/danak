package scripts.asset

import Ui
import scripts.Executable
import java.awt.Color

class SetupDatabase(val assetCommands: AssetCommands) : Executable {
    override fun entryPoint() {
        assetCommands.createTempFolder()
        assetCommands.setShouldSetupDbInSharedPreferences()

        Ui.println("Done!", Color.BLUE)
    }
}