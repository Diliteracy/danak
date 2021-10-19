package scripts.qa

import scripts.Executable
import utils.SystemUtils

class GitPull(val workingDirectory: String) : Executable {
    override fun entryPoint() {
        SystemUtils.runCommand("git config --global credential.helper store", workingDirectory)
        SystemUtils.runCommand("git pull", workingDirectory)
    }
}