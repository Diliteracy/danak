package command

import UnitsXMLMaker
import UnitsXmlLineMaker
import WordChecker
import WordReplacer
import scripts.Executable
import scripts.KCISFcLetCreator

class WordCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory =
        AssetCommandFactory().apply {
            addCommand(1) { execute(UnitsXmlLineMaker()) }
            addCommand(2) { execute(UnitsXMLMaker()) }
            addCommand(3) { execute(WordChecker()) }
            addCommand(4) { execute(WordReplacer()) }
            addCommand(5) { execute(KCISFcLetCreator()) }
        }

    private fun execute(executor: Executable) = executor.entryPoint()
}