package utils

class SystemUtils {
     fun runCommand(command: String) {
        val process = ProcessBuilder(command.split(" ")).inheritIO().start()
        process.waitFor()
    }

    fun runAdbCommand(command: String) {
        runCommand(System.getenv("adb") + " $command")
    }
}