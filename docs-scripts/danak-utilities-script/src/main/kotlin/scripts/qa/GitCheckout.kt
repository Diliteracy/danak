package scripts.qa

import scripts.Executable
import utils.SystemUtils

class GitCheckout(
    val workingDirectory: String,
    val ref: String
) : Executable {
    override fun entryPoint() {
        SystemUtils.runCommand("git checkout $ref", workingDirectory)
    }
}