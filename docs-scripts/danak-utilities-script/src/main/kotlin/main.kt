import command.MainCommandFactory
import utils.ConsoleColors
import utils.colorPrint
import java.io.File
import java.util.*

fun main(args: Array<String>) {
    showBanner()
    val command = MainCommandFactory().initialize()
    while (true) {
        try {
            command.listCommands(
                "Main Menu",
                listOf(
                    "Quit",
                    "Word Utilities",
                    "Asset Utilities"
                ),true
            )
            command.executeCommand(Scanner(System.`in`).nextInt())
        }catch (e:Exception){
        }
    }
}

fun showBanner() {
    colorPrint(File("src/main/resources/banner.txt").readText(),ConsoleColors.YELLOW)
}
