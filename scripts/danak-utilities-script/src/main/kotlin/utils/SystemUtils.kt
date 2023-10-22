package utils

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader


object SystemUtils {
    fun runCommand(command: String, workingDirectory: String? = null) {
        val processBuilder = ProcessBuilder(command.split(" "))
        if (workingDirectory != null)
            processBuilder.directory(File(workingDirectory))
        processBuilder.redirectErrorStream(true);
        val process = processBuilder.start()
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        var line: String?
        while (reader.readLine().also { line = it } != null) {
            line?.let { output ->
                Ui.println(output)
            }
        }
        reader.close()
        process.waitFor()
    }
}