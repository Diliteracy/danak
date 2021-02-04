import java.io.File
import java.io.FileNotFoundException
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.days

fun main() {
    val pathToUnitsXML = openFileDialog("Please select Units.xml", isDir = false,
        FileNameExtensionFilter("XML FILES", "xml"))
    val allWords: MutableList<String> = ArrayList()
    for ((lineNumber, xmlLine) in File(pathToUnitsXML!!).readLines().withIndex()) {
        extractWordOutOfLine(xmlLine).forEach { allWords.add(it) }
    }
    val TH2 =
        "        <unit id=\"%s.OC_Th2.repeat\" target=\"OC_Th2\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"th2/presenter=true/mode=word/showText=false/demo=true/sets=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0036\" ub_index=\"40\" awardStar=\"-1\" />\n"
    val SEGBLEND3 =
        "        <unit id=\"%s.OC_Segblend3\" target=\"OC_Segblend3\" config=\"oc-segblend,oc-literacy-gen\" params=\"segblend3;sbs3/mode=phoneme/showpic=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"en_GB\" icon=\"icon_0549\" ub_index=\"600\" awardStar=\"-1\"/>\n"
    val PUZZLE =
        "<unit id=\"%s.OC_Puzzle\" target=\"OC_Puzzle\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"puzzle;js/format=puzzle4/showtext=none/demo=true/preassembled=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0003\" ub_index=\"5\" awardStar=\"-1\" />"
    val SM2 =
        "<unit id=\"%s.OC_Sm2\" target=\"OC_Sm2\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"sm2/demo=true/demotype=a1/noscenes=8/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0005\" ub_index=\"7\" awardStar=\"-1\" />"
    val SM3a_3N =
        "        <unit id=\"%s.OC_Sm3a.repeat\" target=\"OC_Sm3a\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"sm3;sm3a/demo=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0026\" ub_index=\"29\" awardStar=\"-1\" />\n"
    val WORDAUDIOREC_with_is =
        "        <unit id=\"%s.OC_WordAudioRec.repeat\" target=\"OC_WordAudioRec\" config=\"oc-audiorec,oc-literacy-gen\" params=\"wrec/mode=letter/presenter=true/example=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0128\" ub_index=\"140\" awardStar=\"-1\" />\n"
    val WORDVIDEOREC =
        "        <unit id=\"%s.OC_WordVideoRec\" target=\"OC_WordVideoRec\" config=\"oc-videorec,oc-literacy-gen\" params=\"wordvideorec/demo=true/presenter=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0140\" ub_index=\"153\" awardStar=\"-1\" />\n"
    val WM1_3N =
        "<unit id=\"%s.OC_Wm1\" target=\"OC_Wm1\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"wm1/demo=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_02\" ub_index=\"191\" awardStar=\"-1\" />\n"
    val CRDW =
        "        <unit id=\"%s.OC_Crdw\" target=\"OC_Crdw\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"crdw/demo=false/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0159\" ub_index=\"173\" awardStar=\"-1\" />\n"
    val CRDP =
        "        <unit id=\"%s.OC_Crdp\" target=\"OC_Crdp\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"crdp/demo=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_0155\" ub_index=\"169\" awardStar=\"-1\" />\n"
    val TALKINGHEAD_3N_dastan =
        "        <unit id=\"%s.OC_TalkingHead\" target=\"OC_TalkingHead\" config=\"oc-lettersandsounds,oc-literacy-gen\" params=\"th/breakdown=phoneme/demo=true/words=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_05\" ub_index=\"184\" awardStar=\"-1\" />\n"
    val lg1_Semicolon =
        "        <unit id=\"%sOC_Lg1\" target=\"OC_Lg1\" config=\"oc-listeninggame,oc-literacy-gen\" params=\"lg/type=small/presenter=false/mode1a=%s/size=3/trials=10/distractors=fc_n_سیب;fc_n_بال;fc_n_دَندان\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_39022\" ub_index=\"922\" awardStar=\"-1\" />\n"
    val lg1_semicolon_b =
        "        <unit id=\"%sOC_Lg1\" target=\"OC_Lg1\" config=\"oc-listeninggame,oc-literacy-gen\" params=\"lg/type=small/presenter=false/mode1b=%s/size=3/trials=15\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_39001\" ub_index=\"460\" awardStar=\"-1\" />\n"
    val MGP_with_is =
        "        <unit id=\"%sOC_Mgp\" target=\"OC_Mgp\" config=\"oc-meetletter,oc-literacy-gen\" params=\"mgp/targetletter=is_آ/phaseb=%s/phasec=%s\" targetDuration=\"900\" passThreshold=\"0.5\" catAudio=\"\" lang=\"fa\" icon=\"icon_mgp_1\" ub_index=\"24\" awardStar=\"-1\" />\n"
    allWords
        .distinct()
        .chunked(10)
        .withIndex()
        .forEach {
            var words = ""
            it.value.forEach { word -> words += String.format("%s,", word) }
            words = words.substring(0, words.length - 1)
            print(String.format(SEGBLEND3,
                it.index + 1, words))
        }
}

private val regex = Regex("fc_n_[\\u0600-\\u065F\\u066A-\\u06EF\\u06FA-\\u06FF\\ \\u200C\\_]*")
private fun extractWordOutOfLine(inp: String): List<String> {
    val listResult = ArrayList<String>()
    val matches = regex.findAll(inp)
    matches.iterator().forEach { listResult.add(it.value) }
    listResult.removeIf { t -> t == "fc_" }
    return listResult
}

@Throws(FileNotFoundException::class)
private fun openFileDialog(title: String, isDir: Boolean, filter: FileNameExtensionFilter?): String? {
    with(JFileChooser()) {
        currentDirectory = File(".")
        dialogTitle = title
        fileSelectionMode = when (isDir) {
            true -> JFileChooser.DIRECTORIES_ONLY
            false -> JFileChooser.FILES_ONLY
        }
        fileFilter = filter
        isAcceptAllFileFilterUsed = false
        return when (JFileChooser.APPROVE_OPTION) {
            showOpenDialog(null) -> selectedFile.toString()
            else -> null
        }
    }

}