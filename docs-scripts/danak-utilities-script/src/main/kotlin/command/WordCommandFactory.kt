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
            addCommand(BackCommand) {}
            addCommand("UnitsXmlLineMaker") { execute(UnitsXmlLineMaker()) }
            addCommand("UnitsXmlMaker") { execute(UnitsXMLMaker()) }
            addCommand("WordChecker") { execute(WordChecker()) }
            addCommand("WordReplacer") { execute(WordReplacer()) }
            addCommand("FcLetCreator") { execute(KCISFcLetCreator()) }
            setupCommandMenu {
                showCommandsList("Word Menu")
            }
        }

    private fun execute(executor: Executable) = executor.entryPoint()
}