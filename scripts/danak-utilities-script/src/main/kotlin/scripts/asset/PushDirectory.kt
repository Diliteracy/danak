package scripts.asset

import Ui
import io.OpenFileDialog
import scripts.Executable
import java.awt.Color
import java.io.File
import kotlin.system.exitProcess

class PushDirectory(
    val assetCommands: AssetCommands,
    val directoryToBePushed: String? = null
) : Executable {
    override fun entryPoint() {
        assetCommands.createTempFolder()
        var directory = directoryToBePushed
        if (directory.isNullOrBlank()) {
            directory = Ui.showOpenFileDialog(
                "Select Directory",
                true, null, File(assetCommands.contentDirectory)
            )
            if (directory.isNullOrBlank()) {
                exitProcess(0)
            }
            directory = directory.substringAfter("src/app/src/main/content/")
        }

        assetCommands.removeAssetsFromInternalStorage(directory)
        assetCommands.removeAssetsFromTempDirectory()
        assetCommands.pushAssetsToTempDirectory(directory)
        assetCommands.copyAssetsToInternalStorage(directory)
        assetCommands.removeAssetsFromTempDirectory()

        Ui.println("Done!", Color.BLUE)
    }
}