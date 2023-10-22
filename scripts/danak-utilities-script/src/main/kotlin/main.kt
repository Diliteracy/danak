import command.MainCommandFactory
import java.awt.Color

fun main(args: Array<String>) {
    Ui.initializeUi()

    showBanner()
    try {
        MainCommandFactory().initialize()
    } catch (e: Exception) {
        print(e.printStackTrace())
    }
}


fun showBanner() {
    Ui.println({}.javaClass.getResource("banner.txt").readText(), Color.ORANGE)
}
