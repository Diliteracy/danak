package scripts.qa

import scripts.Executable
import utils.SystemUtils
import java.io.File

class InstallApk(val srcDirectory: String) : Executable {
    override fun entryPoint() {
        val ext = if (System.getProperty("os.name").contains("win")) ".bat" else ""
        val gradlew = File("${srcDirectory}gradlew$ext").canonicalFile
        SystemUtils.runCommand("$gradlew installChildDevDebug", srcDirectory)
    }
}