package command

import scripts.Executable
import scripts.PushAppAssets
import scripts.VideoThumbnailHelper

class AssetCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory {
        val pushAppAssets = PushAppAssets()
        return AssetCommandFactory().apply {
            addCommand(1) { execute(pushAppAssets.pushAllAssets()) }
            addCommand(2) { execute(pushAppAssets.setupDatabase()) }
            addCommand(3) {
                execute(pushAppAssets.pushAllAssets())
                execute(pushAppAssets.setupDatabase())
            }
            addCommand(4) { execute(pushAppAssets.pushDirectory()) }
            addCommand(5) {
                execute(pushAppAssets.pushDirectory("masterlists/community_fa/lists"))
                execute(pushAppAssets.pushDirectory("masterlists/library_fa/lists"))
                execute(pushAppAssets.pushDirectory("masterlists/playzone_fa/lists"))
                execute(pushAppAssets.setupDatabase())
            }
            addCommand(6) { execute(VideoThumbnailHelper()) }
        }
    }

    private fun execute(executor: Executable) = executor.entryPoint()

}