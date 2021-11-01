import command.MainCommandFactory
import utils.ConsoleColors
import utils.colorPrint

fun main(args: Array<String>) {
    showBanner()
    try {
        MainCommandFactory().initialize()
    } catch (e: Exception) {
        print(e.printStackTrace())
    }
}


fun showBanner() {
    colorPrint({}.javaClass.getResource("banner.txt").readText(), ConsoleColors.YELLOW)
}
