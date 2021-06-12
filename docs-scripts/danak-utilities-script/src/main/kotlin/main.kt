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
                    "Quit \uD83D\uDC4B",
                    "Word Menu \uD83D\uDD24",
                    "Asset Menu \uD83D\uDDBC"
                ),true
            )
            command.executeCommand(Scanner(System.`in`).nextInt())
        }catch (e:Exception){
            print(e.cause)
        }
    }

}

fun showBanner() {
    colorPrint(File("src/main/resources/banner.txt").readText(),ConsoleColors.YELLOW)
}
