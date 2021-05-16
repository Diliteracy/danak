package command

import scripts.Executable
import scripts.PushAppAssets

class AssetCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory =
        AssetCommandFactory().apply {
            addCommand(0) { execute(PushAppAssets(false)) }
            addCommand(1) { execute(PushAppAssets(true)) }
        }

    private fun execute(executor: Executable) = executor.entryPoint()

}