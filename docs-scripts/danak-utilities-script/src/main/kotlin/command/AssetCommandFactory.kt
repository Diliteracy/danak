package command

import io.getContentDirectory
import scripts.Executable
import scripts.asset.*

class AssetCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory {
        val assetCommands = AssetCommands(getContentDirectory())
        return AssetCommandFactory().apply {
            addCommand(BackCommand) {}
            addCommand("Push All Assets") { execute(PushAllAssets(assetCommands)) }
            addCommand("Setup Database") { execute(SetupDatabase(assetCommands)) }
            addCommand("Push All Assets + Setup Database") {
                execute(PushAllAssets(assetCommands))
                execute(SetupDatabase(assetCommands))
            }
            addCommand("Push A Directory") { execute(PushDirectory(assetCommands)) }
            addCommand("Update Lists") {
                execute(PushDirectory(assetCommands, "masterlists/community_fa/lists"))
                execute(PushDirectory(assetCommands, "masterlists/library_fa/lists"))
                execute(PushDirectory(assetCommands, "masterlists/playzone_fa/lists"))
                execute(SetupDatabase(assetCommands))
            }
            addCommand("Create Thumbnail") { execute(VideoThumbnailHelper()) }
            setupCommandMenu {
                showCommandsList("Assets Menu")
            }
        }
    }
}