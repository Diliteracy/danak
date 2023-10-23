package command

import Ui
import scripts.Executable
import java.awt.Color


abstract class GenericCommandFactory {
    val backCommand = "Back"
    private val commands = mutableListOf<CommandItem>()
    private lateinit var title: String

    fun showCommandsList(title: String) {
        this.title = title
        Ui.println(title, Color.ORANGE)
        commands.withIndex().forEach { (index, commandItem) ->
            Ui.println("$index => ${commandItem.name}",
                Color.blue)
        }
    }

    fun addCommand(name: String, command: Command) {
        commands.add(CommandItem(name, command))
    }

    fun execute(executor: Executable) = executor.entryPoint()

    fun executeCommand(commandNumber: Int) = commands[commandNumber].command.execute()

    fun setupCommandMenu(menu: () -> Unit) {
        while (true) {
            menu()
            try {
                val input = Ui.showInputDialog(title, "Select an available option.") as String
                val commandNumber = input.toInt()
                if (commandNumber > commands.size - 1) {
                    Ui.println("Select an available option.", Color.RED)
                    continue
                }
                if (commands[commandNumber].name == backCommand)
                    break
                executeCommand(commandNumber)
            } catch (e: NumberFormatException) {
                Ui.println("You should write the index of an available option.", Color.RED)
                continue
            }
        }
    }
}