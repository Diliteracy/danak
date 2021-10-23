package scripts.qa

import scripts.Executable
import utils.SystemUtils
import java.io.File

class InstallApk(val srcDirectory: String) : Executable {
    override fun entryPoint() {
        println("OS Name: ${System.getProperty("os.name")}")
        val ext = if (System.getProperty("os.name").toLowerCase().contains("win")) ".bat" else ""
        val gradlew = File("${srcDirectory}gradlew$ext").canonicalFile
        println("Gradle Wrapper Path: $gradlew")
        SystemUtils.runCommand("$gradlew installChildDevDebug", srcDirectory)
    }
}