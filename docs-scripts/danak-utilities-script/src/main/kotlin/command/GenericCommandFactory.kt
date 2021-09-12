package command

import utils.ConsoleColors
import utils.colorPrint
import java.util.*


abstract class GenericCommandFactory {
    private val commands: HashMap<Int, Command> = HashMap<Int, Command>()
    fun listCommands(title: String?, menu: List<String>, isMain: Boolean) {
        colorPrint("\uD83D\uDCDC $title", ConsoleColors.YELLOW)
        if (!isMain) colorPrint("0 => Back", ConsoleColors.BLUE_BOLD)
        menu.withIndex().forEach { (index, x) ->
            colorPrint("${isMain.let { if (it) index else index + 1 }} => $x", ConsoleColors.BLUE_BOLD)
        }
        print("Enter number: ")
    }

    fun addCommand(name: Int, command: Command) {
        commands[name] = command
    }

    fun executeCommand(name: Int) = commands[name]?.execute()

    fun setupCommandMenu(menu: () -> Unit) {
        while (true) {
            menu()
            val commandNumber = Scanner(System.`in`).nextInt()
            if (commandNumber == 0)
                break
            executeCommand(commandNumber)
        }
    }
}