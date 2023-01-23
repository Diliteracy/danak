package scripts.asset

import io.OpenFileDialog
import scripts.Executable
import utils.ConsoleColors
import utils.colorPrint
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
            directory = OpenFileDialog().open(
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

        colorPrint("Done!", ConsoleColors.BLUE_BOLD)
    }
}