import command.MainCommandFactory
import interactor.MainConsoleInteractor
import java.util.*

fun main(args: Array<String>) {
    val command: MainCommandFactory = MainCommandFactory().initialize(MainConsoleInteractor())
    while (true) {
        command.listCommands(
            "Main Menu", listOf(
                "Quit",
                "UnitsXmlLineMaker",
                "UnitsXmlMaker",
                "WordChecker",
                "WordReplacer",
                "PushAppAssets",
                "PushAppAssets + SetupDB"
            )
        )
        //command.executeCommand(Scanner(System.`in`).nextInt())
        val integer: Int = Scanner(System.`in`).nextInt()
        command.executeCommand(integer)
    }
}