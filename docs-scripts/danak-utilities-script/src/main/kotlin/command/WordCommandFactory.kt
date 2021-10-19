package command

import scripts.word.UnitsXMLMaker
import scripts.word.UnitsXmlLineMaker
import scripts.word.WordChecker
import scripts.word.WordReplacer
import scripts.Executable
import scripts.word.FcLetCreator

class WordCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory =
        AssetCommandFactory().apply {
            addCommand(BackCommand) {}
            addCommand("UnitsXmlLineMaker") { execute(UnitsXmlLineMaker()) }
            addCommand("UnitsXmlMaker") { execute(UnitsXMLMaker()) }
            addCommand("WordChecker") { execute(WordChecker()) }
            addCommand("WordReplacer") { execute(WordReplacer()) }
            addCommand("FcLetCreator") { execute(FcLetCreator()) }
            setupCommandMenu {
                showCommandsList("Word Menu")
            }
        }
}