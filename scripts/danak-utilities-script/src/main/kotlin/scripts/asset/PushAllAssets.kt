package scripts.asset

import Ui
import scripts.Executable
import java.awt.Color

class PushAllAssets(val assetCommands: AssetCommands) : Executable {
    override fun entryPoint() {
        assetCommands.createTempFolder()
        assetCommands.removeAssetsFromInternalStorage()
        assetCommands.removeAssetsFromTempDirectory()
        assetCommands.pushAssetsToTempDirectory()
        assetCommands.copyAssetsToInternalStorage()
        assetCommands.removeAssetsFromTempDirectory()

        Ui.println("Done!", Color.BLUE)
    }
}