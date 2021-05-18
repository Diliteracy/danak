package command

import scripts.Executable
import scripts.PushAppAssets

class AssetCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory {
        val pushAppAssets = PushAppAssets()
        return AssetCommandFactory().apply {
            addCommand(0) { execute(pushAppAssets.pushAllAssets()) }
            addCommand(1) { execute(pushAppAssets.setupDatabase()) }
            addCommand(2) {
                execute(pushAppAssets.pushAllAssets())
                execute(pushAppAssets.setupDatabase())
            }
            addCommand(3) { execute(pushAppAssets.pushDirectory()) }
        }
    }

    private fun execute(executor: Executable) = executor.entryPoint()

}