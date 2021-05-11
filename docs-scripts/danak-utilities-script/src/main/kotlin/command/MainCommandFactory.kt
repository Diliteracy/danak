package command

import UnitsXMLMaker
import interactor.MainConsoleInteractor
import scripts.PushAppAssets

class MainCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(interactor: MainConsoleInteractor): MainCommandFactory =
        MainCommandFactory().apply {
            addCommand(0) { System.exit(0) }
            addCommand(1) { interactor.executeScript(UnitsXMLMaker()) }
            addCommand(2) { interactor.executeScript(UnitsXMLMaker()) }
            addCommand(3) { interactor.executeScript(UnitsXMLMaker()) }
            addCommand(4) { interactor.executeScript(UnitsXMLMaker()) }
            addCommand(5) { interactor.executeScript(PushAppAssets(false)) }
            addCommand(6) { interactor.executeScript(PushAppAssets(true)) }
        }

}