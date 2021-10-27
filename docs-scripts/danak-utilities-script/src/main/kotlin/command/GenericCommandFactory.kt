package command

import scripts.Executable
import utils.ConsoleColors
import utils.colorPrint
import java.util.*


abstract class GenericCommandFactory {
    val BackCommand = "Back"
    private val commands = mutableListOf<CommandItem>()

    fun showCommandsList(title: String) {
        colorPrint("\uD83D\uDCDC $title", ConsoleColors.YELLOW)
        commands.withIndex().forEach { (index, commandItem) ->
            colorPrint("$index => ${commandItem.name}",
                ConsoleColors.BLUE_BOLD)
        }
        print("Enter number: ")
    }

    fun addCommand(name: String, command: Command) {
        commands.add(CommandItem(name, command))
    }

    fun execute(executor: Executable) = executor.entryPoint()

    fun executeCommand(commandNumber: Int) = commands[commandNumber].command.execute()

    fun setupCommandMenu(menu: () -> Unit) {
        while (true) {
            menu()
            val commandNumber = Scanner(System.`in`).nextInt()
            if (commandNumber > commands.size - 1) {
                colorPrint("Select an available option.", ConsoleColors.RED)
                continue
            }
            if (commands[commandNumber].name.equals(BackCommand))
                break
            executeCommand(commandNumber)
        }
    }
}