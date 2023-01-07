package scripts.qa

import scripts.Executable
import utils.SystemUtils

class GitUpdate(
    val workingDirectory: String,
    val ref: String
) : Executable {
    override fun entryPoint() {
        SystemUtils.runCommand("git config --global credential.helper store", workingDirectory)
        SystemUtils.runCommand("git fetch --depth 1", workingDirectory)
        SystemUtils.runCommand("git reset --hard $ref", workingDirectory)
        SystemUtils.runCommand("git clean -dfx", workingDirectory)
    }
}