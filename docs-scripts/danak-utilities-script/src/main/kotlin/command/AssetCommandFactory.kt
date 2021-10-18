package command

import scripts.Executable
import scripts.PushAppAssets
import scripts.VideoThumbnailHelper

class AssetCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory {
        val pushAppAssets = PushAppAssets()
        return AssetCommandFactory().apply {
            addCommand(BackCommand) {}
            addCommand("Push All Assets") { execute(pushAppAssets.pushAllAssets()) }
            addCommand("Setup Database") { execute(pushAppAssets.setupDatabase()) }
            addCommand("Push All Assets + Setup Database") {
                execute(pushAppAssets.pushAllAssets())
                execute(pushAppAssets.setupDatabase())
            }
            addCommand("Push A Directory") { execute(pushAppAssets.pushDirectory()) }
            addCommand("Update Lists") {
                execute(pushAppAssets.pushDirectory("masterlists/community_fa/lists"))
                execute(pushAppAssets.pushDirectory("masterlists/library_fa/lists"))
                execute(pushAppAssets.pushDirectory("masterlists/playzone_fa/lists"))
                execute(pushAppAssets.setupDatabase())
            }
            addCommand("Create Thumbnail") { execute(VideoThumbnailHelper()) }
            setupCommandMenu {
                showCommandsList("Assets Menu")
            }
        }
    }

    private fun execute(executor: Executable) = executor.entryPoint()

}