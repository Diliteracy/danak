import command.MainCommandFactory
import java.util.*

fun main(args: Array<String>) {
    val command = MainCommandFactory().initialize()
    while (true) {
        try {
            command.listCommands(
                "Main Menu",
                listOf(
                    "Quit",
                    "Word Utilities",
                    "Asset Utilities"
                )
            )
            command.executeCommand(Scanner(System.`in`).nextInt())
        }catch (e:Exception){
        }
    }
}