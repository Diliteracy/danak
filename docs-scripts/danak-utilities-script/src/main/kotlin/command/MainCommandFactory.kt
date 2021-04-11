package command

import interactor.MainConsoleInteractor

class MainCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(interactor: MainConsoleInteractor): MainCommandFactory =
        MainCommandFactory().apply {
            addCommand(0) { interactor.doSomething() }
        }

}