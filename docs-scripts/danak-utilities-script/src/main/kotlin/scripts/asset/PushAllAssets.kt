package scripts.asset

import scripts.Executable
import utils.ConsoleColors
import utils.colorPrint

class PushAllAssets(val assetCommands: AssetCommands) : Executable {
    override fun entryPoint() {
        assetCommands.createTempFolder()
        assetCommands.removeAssetsFromInternalStorage()
        assetCommands.removeAssetsFromTempDirectory()
        assetCommands.pushAssetsToTempDirectory()
        assetCommands.copyAssetsToInternalStorage()
        assetCommands.removeAssetsFromTempDirectory()

        colorPrint("Done!", ConsoleColors.BLUE_BOLD)
    }
}