package utils

import java.io.File

object SystemUtils {
    fun runCommand(command: String, workingDirectory: String? = null) {
        val process = ProcessBuilder(command.split(" ")).inheritIO()
        if (workingDirectory != null)
            process.directory(File(workingDirectory))
        process.start().waitFor()
    }

    fun runAdbCommand(command: String) {
        runCommand(System.getenv("adb") + " $command")
    }
}