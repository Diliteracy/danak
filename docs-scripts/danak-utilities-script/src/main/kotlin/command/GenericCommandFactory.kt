package command

import java.util.HashMap


abstract class GenericCommandFactory {
    private val commands: HashMap<Int, Command> = HashMap<Int, Command>()
    fun listCommands(title: String?, menu: List<String>) {
        println("***$title***")
        menu.withIndex().forEach { (index, x) ->
            println("$index - $x")
        }
        print("Enter number: ")
    }

    fun addCommand(name: Int, command: Command) {
        commands[name] = command
    }

    fun executeCommand(name: Int) = commands[name]?.execute()
}