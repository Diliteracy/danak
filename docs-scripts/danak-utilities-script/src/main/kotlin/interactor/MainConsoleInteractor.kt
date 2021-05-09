package interactor

import command.GenericCommandFactory
import main
import scripts.Executable


class MainConsoleInteractor {
   fun executeScript(executable: Executable){
       executable.entryPoint()
   }
}