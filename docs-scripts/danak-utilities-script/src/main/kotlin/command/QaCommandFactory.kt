package command

import io.getContentDirectory
import io.getRootDirectory
import io.getSrcDirectory
import scripts.asset.AssetCommands
import scripts.asset.PushAllAssets
import scripts.asset.SetupDatabase
import scripts.qa.GitCheckout
import scripts.qa.GitPull
import scripts.qa.InstallApk

class QaCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): QaCommandFactory {
        val srcDirectory = getSrcDirectory()
        val assetCommands = AssetCommands(getContentDirectory())
        return QaCommandFactory().apply {
            addCommand(BackCommand) { }
            addCommand("Update App") {
                execute(GitCheckout(srcDirectory, "develop"))
                execute(GitPull(srcDirectory))
                execute(InstallApk(srcDirectory))
                execute(PushAllAssets(assetCommands))
                execute(SetupDatabase(assetCommands))
            }
            setupCommandMenu {
                showCommandsList("QA Menu")
            }
        }
    }
}