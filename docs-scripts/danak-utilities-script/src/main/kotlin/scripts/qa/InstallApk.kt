package scripts.qa

import scripts.Executable
import utils.SystemUtils
import java.io.File

class InstallApk(val srcDirectory: String) : Executable {
    override fun entryPoint() {
        val gradlew = File("${srcDirectory}gradlew").canonicalFile
        SystemUtils.runCommand("$gradlew installChildDevDebug", srcDirectory)
    }
}