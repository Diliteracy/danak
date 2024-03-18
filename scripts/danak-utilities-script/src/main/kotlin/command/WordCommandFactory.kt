package command

import scripts.word.*

class WordCommandFactory : GenericCommandFactory() {
    /* Factory pattern */
    fun initialize(): AssetCommandFactory =
        AssetCommandFactory().apply {
            addCommand(backCommand) {}
            addCommand("UnitsXmlLineMaker") { execute(UnitsXmlLineMaker()) }
            addCommand("UnitsXmlMaker") { execute(UnitsXMLMaker()) }
            addCommand("WordChecker") { execute(WordChecker()) }
            addCommand("WordReplacer") { execute(WordReplacer()) }
            addCommand("FcLetCreator") { execute(FcLetCreator()) }
            addCommand("ListSearchEngine") { execute(ListSearchEngine()) }
            setupCommandMenu {
                showCommandsList("Word Menu")
            }
        }
}
