package org.onebillion.onecourse.savadd;

import android.graphics.PointF;
import android.graphics.RectF;
import android.util.ArrayMap;
import android.util.DisplayMetrics;

import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.controls.OBGroup;
import org.onebillion.onecourse.controls.OBImage;
import org.onebillion.onecourse.mainui.MainActivity;
import org.onebillion.onecourse.mainui.OBSectionController;
import org.onebillion.onecourse.mainui.oc_community.OCM_ChildMenu;
import org.onebillion.onecourse.mainui.oc_playzone.OC_PlayZoneAsset;
import org.onebillion.onecourse.utils.OBAnalytics;
import org.onebillion.onecourse.utils.OBAnalyticsManager;
import org.onebillion.onecourse.utils.OBConfigManager;
import org.onebillion.onecourse.utils.OBUtils;
import org.onebillion.onecourse.utils.OBXMLManager;
import org.onebillion.onecourse.utils.OB_Maths;
import org.onebillion.onecourse.utils.OCM_FatController;
import org.onebillion.onecourse.utils.OCM_FatReceiver;
import org.onebillion.onecourse.utils.OCM_MlUnit;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.onebillion.onecourse.mainui.OBViewController.MainViewController;
import static org.onebillion.onecourse.utils.OCM_FatController.KCIS_UPDATE_GRID;
import static org.onebillion.onecourse.utils.OCM_FatController.KCIS_UPDATE_STARS;
import static org.onebillion.onecourse.utils.OCM_FatController.MAX_PZ_ASSETS;
import static org.onebillion.onecourse.utils.OCM_FatController.commandWith;

/**
 * Mohammad Hanifi: Fat Controller is the main source of logic of the software.
 */
public class KCIS_FatController {
    // Dummy data for testing
    public static int studyUnitsCounter = 0;
    public static int remedialUnitsCounter = 0;
    public static List<OCM_MlUnit> studyUnits = new ArrayList<>(Arrays.asList(
            new OCM_MlUnit(
                    "OC_DiagnosticsIntro", "icon_0001", "diagnostics",
                    "oc-diagnostics,oc-literacy-gen,oc-numeracy-gen", "OC_DiagnosticsIntro", "fa", 0.5f,
                    1, 1, "1", 1, 900, 0, 0, 6),
            new OCM_MlUnit(
                    "OC_SectionIT", "icon_0002", "eventit",
                    "oc-introduction", "OC_SectionIT", "fa", 0.5f,
                    1, 1, "2", 2, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Puzzle", "icon_0003", "puzzle;js/format=puzzle4/showtext=none/demo=true/preassembled=true/words=fc_اُردک,fc_اَسب_آبی,fc_زرافه,fc_فیل,fc_مار,fc_طوطی,fc_تمساح",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Puzzle", "fa", 0.5f,
                    1, 1, "3", 3, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Th2", "icon_0004", "th5/presenter=false/mode=sfx/showText=false/demo=true/sets=th_sfx_animal_duck,th_sfx_animal_frog,th_sfx_animal_duck;th_sfx_animal_sheep,th_sfx_animal_hen,th_sfx_animal_hen;th_sfx_animal_monkey,th_sfx_animal_frog,th_sfx_animal_frog;th_sfx_instrument_drum,th_sfx_car_horn,th_sfx_instrument_drum;th_sfx_instrument_maracas,th_sfx_instrument_drum,th_sfx_instrument_maracas;th_sfx_bell_3,th_sfx_blop_1,th_sfx_blop_1;th_sfx_clack_2,th_sfx_notes_sequence_2,th_sfx_notes_sequence_2;th_sfx_whistle_1,th_sfx_woosh_1,th_sfx_woosh_1",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Th2", "fa", 0.5f,
                    1, 1, "4", 4, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sm2", "icon_0005", "sm2/demo=true/demotype=a1/noscenes=8/words=fc_آفتاب,fc_لپه,fc_اُردک,fc_کلاه,fc_قایق,fc_گربه,fc_لیوان,fc_کاپشن,fc_سیب,fc_پرده,fc_طاق,fc_بام,fc_جیب,fc_خواهر,fc_فروشنده",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Sm2", "fa", 0.5f,
                    1, 1, "5", 5, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx.xr-averytallman", "icon_0027", "strdme/page=0/demo=false/arrowdemo=true",
                    "oc-reading/books/xr-averytallman", "OC_ReadingReadToMeNTx", "fa", 0.5f,
                    1, 1, "6", 6, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx.xr-averytallman", "icon_0028", "strdme/page=0/cq=true/demo=false/arrowdemo=true",
                    "oc-reading/books/xr-averytallman", "OC_ReadingReadToMeNTx", "fa", 0.5f,
                    1, 1, "7", 7, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sorting_S1", "icon_0013", "event1",
                    "oc-sorting", "OC_Sorting_S1", "fa", 0.5f,
                    1, 1, "8", 8, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sorting_S2", "icon_0014", "event2",
                    "oc-sorting", "OC_Sorting_S2", "fa", 0.5f,
                    1, 1, "9", 9, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sorting_S3", "icon_0015", "event3",
                    "oc-sorting", "OC_Sorting_S3", "fa", 0.5f,
                    1, 1, "10", 10, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sorting_S4", "icon_0029", "event4",
                    "oc-sorting", "OC_Sorting_S4", "fa", 0.5f,
                    1, 1, "11", 11, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sorting_S5", "icon_0030", "event5",
                    "oc-sorting", "OC_Sorting_S5", "fa", 0.5f,
                    1, 1, "12", 12, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Mgp", "icon_mgp_1", "mgp/targetletter=is_آ/phaseb=fc_آب,fc_آتش,fc_آرد,fc_آفتاب,fc_آسمان/phasec=is_ک,is_ب,is_د,is_س,is_گ,is_ر,is_پ,is_ف,is_ه,is_ظ,is_ی,is_و,is_چ,is_ت,is_ل",
                    "oc-meetletter,oc-literacy-gen", "OC_Mgp", "fa", 0.5f,
                    1, 1, "13", 13, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_LetterTrace", "icon_11000", "lt/letter=آ/notraces=4/intro=true",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_LetterTrace", "fa", 0.5f,
                    1, 1, "14", 14, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_WordAudioRec", "icon_0128", "wrec/mode=letter/presenter=true/example=true/words=fc_آب,is_آ;fc_آتش,is_آ;fc_آرد,is_آ;fc_آفتاب,is_آ;fc_آسمان,is_آ",
                    "oc-audiorec,oc-literacy-gen", "OC_WordAudioRec", "fa", 0.5f,
                    1, 1, "15", 15, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Hw1", "icon_11005", "hw/demo=true/presenter=true/target=is_آ",
                    "oc-handwriting,oc-literacy-gen", "OC_Hw1", "fa", 0.5f,
                    1, 1, "16", 16, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Sm3a", "icon_0026", "sm3;sm3a/demo=true/words=fc_آب,fc_بادام\u200Cزمینی,fc_پارچ;fc_آتش,fc_تخته_سیاه,fc_باران;fc_آرد,fc_باغ\u200Cوحش,fc_بازی;fc_آفتاب,fc_خرگوش,fc_خندان;fc_آسمان,fc_مداد,fc_چادر",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Sm3a", "fa", 0.5f,
                    1, 1, "17", 17, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S1", "icon_0044", "event1",
                    "oc-countingto3", "OC_CountingTo3_S1", "fa", 0.5f,
                    1, 1, "18", 18, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S2", "icon_0045", "event2",
                    "oc-countingto3", "OC_CountingTo3_S2", "fa", 0.5f,
                    1, 1, "19", 19, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S3", "icon_0059", "event3",
                    "oc-countingto3", "OC_CountingTo3_S3", "fa", 0.5f,
                    1, 1, "20", 20, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S4", "icon_0060", "event4",
                    "oc-oc-countingto3", "OC_CountingTo3_S4", "fa", 0.5f,
                    1, 1, "21", 21, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S5", "icon_0075", "event5",
                    "oc-countingto3", "OC_CountingTo3_S5", "fa", 0.5f,
                    1, 1, "22", 22, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S6", "icon_0089", "event6",
                    "oc-countingto3", "OC_CountingTo3_S6", "fa", 0.5f,
                    1, 1, "23", 23, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_CountingTo3_S7", "icon_0090", "event7",
                    "oc-countingto3", "OC_CountingTo3_S7", "fa", 0.5f,
                    1, 1, "24", 24, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S1", "icon_0103", "event1",
                    "oc-patterns", "OC_Patterns_S1", "fa", 0.5f,
                    1, 1, "25", 25, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S2", "icon_0971", "event2",
                    "oc-patterns", "OC_Patterns_S2", "fa", 0.5f,
                    1, 1, "26", 26, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S3", "icon_0986", "event3",
                    "oc-patterns", "OC_Patterns_S3", "fa", 0.5f,
                    1, 1, "27", 27, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S4", "icon_0987", "event4",
                    "oc-patterns", "OC_Patterns_S4", "fa", 0.5f,
                    1, 1, "28", 28, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S5", "icon_1000", "event5",
                    "oc-patterns", "OC_Patterns_S5", "fa", 0.5f,
                    1, 1, "29", 29, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S6", "icon_0134", "event6",
                    "oc-patterns", "OC_Patterns_S6", "fa", 0.5f,
                    1, 1, "30", 30, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Patterns_S7", "icon_0135", "event7",
                    "oc-patterns", "OC_Patterns_S7", "fa", 0.5f,
                    1, 1, "31", 31, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Wm1", "icon_02", "wm1/demo=true/words=fc_آب,fc_آرد,fc_باد;fc_بابا,fc_داد,fc_مداد;fc_بار,fc_مار,fc_مرد;fc_دام,fc_دُم,fc_داس",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Wm1", "fa", 0.5f,
                    1, 1, "32", 32, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Crdw", "icon_0159", "crdw/demo=false/words=fc_باد,fc_بام,fc_آب,fc_بابا,fc_مداد,fc_مادر",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Crdw", "fa", 0.5f,
                    1, 1, "33", 33, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Crdp", "icon_0155", "crdp/demo=true/words=fc_باد,fc_مداد,fc_آب,fc_بابا",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_Crdp", "fa", 0.5f,
                    1, 1, "34", 34, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_WordVideoRec", "icon_0140", "wordvideorec/demo=true/presenter=true/words=fc_من,fc_ما,fc_آن,fc_آب,fc_دَر,fc_دُم,fc_نَم,fc_کم",
                    "oc-videorec,oc-literacy-gen", "OC_WordVideoRec", "fa", 0.5f,
                    1, 1, "35", 35, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S1", "icon_0149", "event1",
                    "oc-counting4to6", "OC_Counting4To6_S1", "fa", 0.5f,
                    1, 1, "36", 36, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S2", "icon_0163", "event2",
                    "oc-counting4to6", "OC_Counting4To6_S2", "fa", 0.5f,
                    1, 1, "37", 37, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S3", "icon_0164", "event3",
                    "oc-counting4to6", "OC_Counting4To6_S3", "fa", 0.5f,
                    1, 1, "38", 38, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S4", "icon_0165", "event4",
                    "oc-counting4to6", "OC_Counting4To6_S4", "fa", 0.5f,
                    1, 1, "39", 39, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S5", "icon_0194", "event5",
                    "oc-counting4to6", "OC_Counting4To6_S5", "fa", 0.5f,
                    1, 1, "40", 40, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S6", "icon_0195", "event6",
                    "oc-counting4to6", "OC_Counting4To6_S6", "fa", 0.5f,
                    1, 1, "41", 41, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting4To6_S7", "icon_0210", "event7",
                    "oc-counting4to6", "OC_Counting4To6_S7", "fa", 0.5f,
                    1, 1, "42", 42, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_TalkingHead", "icon_05", "th/breakdown=phoneme/demo=true/words=fc_آب,fc_آن,fc_باد;fc_آرد,fc_داد,fc_th_مداد;fc_th_من,fc_ما,fc_نام;fc_بام,fc_مار,fc_بار;fc_th_مرد,fc_th_درد,fc_دُم;fc_نَم,fc_بَد,fc_بار;fc_دام,fc_داد,fc_نام/answers=fc_آب,fc_داد,fc_th_من,fc_بار,fc_th_درد,fc_بار,fc_دام",
                    "oc-lettersandsounds,oc-literacy-gen", "OC_TalkingHead", "fa", 0.5f,
                    1, 1, "43", 43, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Lg3", "icon_0959", "lg/type=small/presenter=false/mode1b=10,11,12,13,14,15,16,17,18,19,20,25,30,35,40,45,50,60,70,80,90/size=4/trials=20",
                    "oc-listeninggame,oc-numeracy-gen", "OC_Lg3", "fa", 0.5f,
                    1, 1, "44", 44, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Counting7To10_S3", "icon_0239", "event3",
                    "oc-counting7to10", "OC_Counting7To10_S3", "fa", 0.5f,
                    1, 1, "45", 45, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Lg1", "icon_lg1_4", "lg/type=small/presenter=true/mode1b=is_آ,l;is_ب,l;is_ن,l/size=4/trials=20/distractors=is_ر,l;is_خوا,l;is_ز,l;is_ف,l;is_او,l;is_س,l;is_ش,l;is_ژ,l;is_ه,l;is_اُ,l;is_و,l;is_ع,l;is_د,l;is_ت,l;is_چ,l;is_ک,l;is_ای,l",
                    "oc-listeninggame,oc-literacy-gen", "OC_Lg1", "fa", 0.5f,
                    1, 1, "45", 45, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "2.3.9.OC_Lg1", "icon_lg1_4", "lg/type=small/presenter=false/mode1a=fc_نان,fc_بام,fc_اَنگور;fc_نمک,fc_اَنبار,fc_اُلاغ;fc_نخود,fc_شکر,fc_لیوان;fc_نامه,fc_آموزگار,fc_آینه;fc_نوک,fc_باغ\u200Cوحش,fc_برف;fc_نردبان,fc_بز,fc_پرواز/size=3/trials=10",
                    "oc-listeninggame,oc-literacy-gen", "OC_Lg1", "fa", 0.5f,
                    1, 1, "45", 45, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "2.3.9.OC_Lg1", "icon_lg1_4", "lg/type=small/presenter=false/mode1b=fc_کاپشن;fc_کلبه;fc_بادبزن;fc_بوق;fc_راه;fc_روستا;fc_رخت;fc_ردپا/size=3/trials=10/distractors=fc_رقص;fc_زنگ;fc_عروسک;fc_کیف",
                    "oc-listeninggame,oc-literacy-gen", "OC_Lg1", "fa", 0.5f,
                    1, 1, "45", 45, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "2.3.9.OC_Lg1", "icon_lg1_4", "lg/type=small/presenter=false/mode1a=fc_کشو;fc_لیمو;fc_خیس;fc_گربه;fc_جوهر;fc_زرافه;fc_هویج",
                    "oc-listeninggame,oc-literacy-gen", "OC_Lg1", "fa", 0.5f,
                    1, 1, "45", 45, 900, 0, 0, 0)
    ));

    public static List<OCM_MlUnit> playzoneUnits = new ArrayList<>(Arrays.asList(
            new OCM_MlUnit(
                    "OC_BedtimeStory", "icon_story", "bedtimestories",
                    "oc-reading/books/xr-shirinvamorghha,oc-playzone", "OC_BedtimeStory", "fa", 0.5f,
                    2, 1, "1", 1, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_PrepM1", "icon_prepm", "prepm1/testmode=units",
                    "oc-prepm,oc-numeracy-gen", "OC_PrepM1", "fa", 0.5f,
                    2, 1, "2", 2, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Library", "icon_library", "library",
                    "oc-playzone", "OC_Library", "fa", 0.5f,
                    2, 1, "3", 3, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_PlayZoneTypewrite", "icon_type", "typewrite/keyboard=گ,چ,ج,ح,خ",
                    "oc-playzone", "OC_PlayZoneTypewrite", "fa", 0.5f,
                    2, 1, "4", 4, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_PlayZoneVideo", "icon_camera", "video",
                    "oc-playzone", "OC_PlayZoneVideo", "fa", 0.5f,
                    2, 1, "5", 5, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_VideoPlayback", "icon_video", "menu/playlist=playlist_fa",
                    "oc-video", "OC_VideoPlayback", "fa", 0.5f,
                    2, 1, "3", 3, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_Doodle", "icon_doodle", "doodle",
                    "oc-playzone", "OC_Doodle", "fa", 0.5f,
                    2, 1, "3", 3, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_FlappyWord", "icon_bord", "event/mode=letter/words=fc_پارچ,fc_زرد,fc_توپ",
                    "oc-flappyword,oc-literacy-gen", "OC_FlappyWord", "fa", 0.5f,
                    2, 1, "3", 3, 900, 0, 0, 0)
    ));

    public static List<OCM_MlUnit> libraryData = new ArrayList<>(Arrays.asList(
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx", "icon_0063", "strdmetx/page=0/demo=none/intro=0",
                    "oc-reading/books/xr-zamaisastar", "OC_ReadingReadToMe", "fa", 0.5f,
                    3, 1, "1", 1, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx", "icon_0018", "strdmetx/page=0/demo=none/intro=0",
                    "oc-reading/books/xr-redball", "OC_ReadingReadToMe", "fa", 0.5f,
                    3, 1, "2", 2, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx", "icon_0061", "strdmetx/page=0/demo=none/intro=0",
                    "oc-reading/books/xr-samirbox", "OC_ReadingReadToMe", "fa", 0.5f,
                    3, 1, "3", 3, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx", "icon_0769", "strdmetx/page=0/demo=none/intro=0",
                    "oc-reading/books/xr-notafraid", "OC_ReadingReadToMe", "fa", 0.5f,
                    3, 1, "4", 4, 900, 0, 0, 0),
            new OCM_MlUnit(
                    "OC_ReadingReadToMeNTx", "icon_0417", "strdmetx/page=0/demo=none/intro=0",
                    "oc-reading/books/xr-pendocow", "OC_ReadingReadToMe", "fa", 0.5f,
                    3, 1, "5", 5, 900, 0, 0, 0)
    ));

    public static List<OC_PlayZoneAsset> playZoneAssetsData = new ArrayList<>();

    public static List<OCM_MlUnit> gridUnits = studyUnits.subList(0, getUnitCount());

    public static List<OCM_MlUnit> remedialUnits = new ArrayList<>();

    public static List<OBGroup> stars = new ArrayList<>();

    public static Map<String, Object> lastUnit = new HashMap<>();

    public static boolean isOnBackButtonClicked = false;

    public static int numberOfRows = 0;
    public static int numberOfUnitsInARow = 0;

    public static boolean allowsTimeOuts = false;
    public static int maxUnitAttemptsCount = 1;

    // button methods
    public static void onNextGridButtonClicked(OCM_FatReceiver menu) {
        gridUnits = studyUnits.subList(getUnitCount(), getUnitCount() * 2);
        menu.receiveCommand(commandWith(KCIS_UPDATE_GRID, null));
    }

    public static void onPreviousGridButtonClicked(OCM_FatReceiver menu) {
        gridUnits = studyUnits.subList(0, getUnitCount());
        menu.receiveCommand(commandWith(KCIS_UPDATE_GRID, null));
    }

    public static void setNextGridButtonVisibility(boolean show) {
        if (show)
            MainViewController().nextGridButton.setOpacity(1.0f);
        else
            MainViewController().nextGridButton.setOpacity(0.0f);
        MainViewController().nextGridButton.setHidden(!show);
    }

    public static void setPreviousGridButtonVisibility(boolean show) {
        if (show)
            MainViewController().previousGridButton.setOpacity(1.0f);
        else
            MainViewController().previousGridButton.setOpacity(0.0f);
        MainViewController().previousGridButton.setHidden(!show);
    }


    // plist methods
    public static Map<String, Object> loadDefaultConfigPLIST(OBConfigManager configManager) throws Exception {
        Map<String, Object> config = new HashMap<>();

        String configPath = BuildConfig.SETTINGS_FILE;
        InputStream fileInputStream = MainActivity.mainActivity.getAssets().open(configPath);
        OBXMLManager xmlManager = new OBXMLManager();
        //
        config = (Map<String, Object>) xmlManager.parsePlist(fileInputStream);
        //
        // Convert string colours into integer colours
        List<String> cols = (List<String>) config.get(OBConfigManager.SKIN_COLOURS);
        List<Integer> newSkinColours = new ArrayList<Integer>();
        for (String s : cols) {
            int col = OBUtils.colorFromRGBString(s);
            newSkinColours.add(Integer.valueOf(col));
        }
        config.put(OBConfigManager.SKIN_COLOURS, newSkinColours);
        //
        // Convert cloth colour string into colour
        String clothColourString = (String) config.get(OBConfigManager.LOCALISATION_CLOTH_COLOUR);
        if (clothColourString != null && clothColourString instanceof String) {
            int clothColour = OBUtils.colorFromRGBString(clothColourString);
            config.put(OBConfigManager.LOCALISATION_CLOTH_COLOUR, Integer.valueOf(clothColour));
        }

        return config;
    }

    public static Map<String, Float> loadDefaultSFXVolumesPLIST(OBConfigManager configManager) throws Exception {
        Map<String, Float> sfxVolumes = new HashMap<>();

        InputStream pis = MainActivity.mainActivity.getAssets().open("sfxvols.plist");
        OBXMLManager xmlManager = new OBXMLManager();
        Map<String, String> smap = (Map<String, String>) xmlManager.parsePlist(pis);
        for (String k : smap.keySet()) {
            sfxVolumes.put(k, Float.parseFloat(smap.get(k)));
        }

        return sfxVolumes;
    }


    // data methods
    public static Map<String, Object> getNextUnitData() {
        Map<String, Object> dict = new ArrayMap<>();

        if (studyUnitsCounter < getUnitCount()) {
            dict.put("unit", studyUnits.get(studyUnitsCounter++));
            dict.put("community", false);
            dict.put("unitOrder", studyUnitsCounter);
        } else if (remedialUnitsCounter < remedialUnits.size()) {
            dict.put("unit", remedialUnits.get(remedialUnitsCounter++));
            dict.put("community", false);
            dict.put("unitOrder", studyUnitsCounter); // maybe something special for remedial units?
        } else {
            dict.put("community", true);
            dict.put("unitOrder", 0);
        }

        lastUnit = dict;

        return dict;
    }

    public static List<OCM_MlUnit> getUnitsForGrid() {
        ArrayList<OCM_MlUnit> result = new ArrayList<>();
        result.addAll(gridUnits);
        result.addAll(remedialUnits);
        return result;
    }

    public static List<OCM_MlUnit> getUnitsForPlayzone() {
        return playzoneUnits;
    }

    public static Map<Integer, List<OCM_MlUnit>> getUnitsForLibrary() {
        Map<Integer, List<OCM_MlUnit>> unitsMap = new ArrayMap();
        unitsMap.put(1, libraryData);
        unitsMap.put(2, libraryData);
        unitsMap.put(3, libraryData);
        return unitsMap;
    }

    public static List<OC_PlayZoneAsset> getPlayZoneAssetForCurrentUser() {
        List<OC_PlayZoneAsset> assets = playZoneAssetsData;
        if (assets.size() > MAX_PZ_ASSETS) {
            for (int i = MAX_PZ_ASSETS; i < assets.size(); i++) {
                OC_PlayZoneAsset asset = assets.get(i);
                asset.deleteAssetData();
            }
            assets = assets.subList(0, MAX_PZ_ASSETS);
        }

        return assets;
    }

    public static boolean savePlayZoneAssetForCurrentUserType(int type,
                                                              String thumbnail,
                                                              Map<String, String> params) {
        OBAnalyticsManager.sharedManager.playZoneAssetCreated(type, params);
        //
        boolean result = false;
        StringBuffer mutableString = new StringBuffer();
        for (String key : params.keySet()) {
            if (mutableString.length() > 0)
                mutableString.append(";");
            mutableString.append(String.format("%s=%s", key, params.get(key)));
        }
        playZoneAssetsData.add(0,
                new OC_PlayZoneAsset(
                        0, type, 0, 0, mutableString.toString(), thumbnail, 0
                )
        );
        return result;
    }

    public static void saveExtraUnits(OCM_FatReceiver menu, List<Integer> unitList) {
        for (int i = 0 ; i < unitList.size() ; i++) {
            OCM_MlUnit unit = new OCM_MlUnit(studyUnits.get(unitList.get(i)));
            unit.isRemedial = true;
            unit.isDone = false;
            unit.unitIndex = i+1;
            remedialUnits.add(unit);
        }
        menu.receiveCommand(commandWith(KCIS_UPDATE_GRID, null));
        menu.receiveCommand(commandWith(KCIS_UPDATE_STARS, null));
    }


    // session methods
    public static int getUnitCount() {
        return 15;
    }

    public static int currentSessionStandardUnitCount(int currentSessionId) {
        if (currentSessionId < 0)
            return 0;
        return studyUnitsCounter;
    }

    public static int getCurrentDay() {
        return 5;
    }

    public static int getCurrentWeek() {
        return 1;
    }

    public static int getMaxStudyWeek() {
        return 60;
    }


    // star methods
    public static List<Integer> getStarsForSession() {
        List<Integer> coloursList = new ArrayList<>();
        for (OBGroup star : stars) {
            if (star.propertyValue("starColor") != null) {
                int starColour = (Integer) star.propertyValue("starColor");
                coloursList.add(starColour);
            } else {
                coloursList.add(-1);
            }
        }
        return coloursList;
    }

    public static void addStarsWithProperColour(OCM_ChildMenu menu, int starNum, int colourNum) {
        OBGroup star = (OBGroup) menu.objectDict.get("top_bar_star_1").copy();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width = displayMetrics.widthPixels;
        int height = Math.round(menu.objectDict.get("icon_big").copy().frame.top);

        RectF rect = new RectF(star.width(), star.height(), width - star.width(), height - star.height());

        int starsInARow = Math.round(rect.width() / (star.width() + star.width() / 4));
        int i = (starNum - 1) % starsInARow;
        int j = (starNum - 1) / starsInARow;
        float w = rect.width() / (starsInARow - 1);
        int numOfRows = getUnitCount() / starsInARow;
        numOfRows = numOfRows <= 0 ? 1 : numOfRows;
        float h = rect.height() / (
                KCIS_FatController.getUnitCount() % starsInARow == 0 && numOfRows != 1 ?
                        numOfRows - 1 : numOfRows
        );
        float x = rect.left + (i * w);
        float y = rect.top + (j * h);

        star.setPosition(x, y);

        menu.colourStar(star, colourNum);
        stars.add(star);
        menu.attachControl(star);
        star.show();
    }

    // grid methods
    public static void loadUnitsGrid(OCM_ChildMenu menu, List<OBGroup> list, List<OCM_MlUnit> unitsList, boolean show) {
        OBControl workrect = menu.objectDict.get("work_rect");

        workrect.setScale(1.2f);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width = displayMetrics.widthPixels;
        OBControl templateControl = menu.objectDict.get("icon_small");
        workrect.setWidth(width - (templateControl.width() + templateControl.width() / 1.5f));

        OBGroup smallStar = (OBGroup) menu.objectDict.get("icon_small_star");
        PointF relativeStarLoc = OB_Maths.relativePointInRectForLocation(smallStar.position(), menu.objectDict.get("icon_small").frame());
        int index = 0;
        for (OCM_MlUnit unit : unitsList) {
            OBImage unitIcon = menu.loadIconForUnit(unit, true);

            int unitsInARow = Math.round(workrect.width() / unitIcon.width());
            numberOfUnitsInARow = unitsInARow;
            int i = index % unitsInARow;
            int j = index / unitsInARow;
            float w = workrect.width() / (unitsInARow - 1);
            int numOfRows = KCIS_FatController.getUnitsForGrid().size() / unitsInARow;
            numberOfRows = numOfRows + 1;
            numOfRows = numOfRows <= 1 ? 2 : numOfRows;
            float h = workrect.height() / (
                    KCIS_FatController.getUnitCount() % unitsInARow == 0 && numOfRows != 2 ?
                            numOfRows - 1 : numOfRows
            );
            float x = workrect.left() + (i * w);
            float y = workrect.top() + (j * h);

            unitIcon.setPosition(x, y);

            OBGroup star = (OBGroup) smallStar.copy();

            unitIcon.setZPosition(1);
            star.setZPosition(2);

            star.setPosition(OB_Maths.locationForRect(relativeStarLoc, unitIcon.frame()));
            if (show)
                star.show();
            menu.colourStar(star, -1);
            OBGroup groupUnit = new OBGroup(Arrays.asList((OBControl) unitIcon));
            OBGroup buttonGroup = new OBGroup(Arrays.asList((OBControl) groupUnit, star));
            buttonGroup.objectDict.put("star", star);
            buttonGroup.objectDict.put("icon", unitIcon);
            menu.setObjectShadow(groupUnit, unitIcon);
            unitIcon.setShadowOpacity(0);
            groupUnit.sizeBoundsToShadow();
            buttonGroup.setProperty("completed", false);
            if (!show)
                buttonGroup.hide();
            buttonGroup.setProperty("unit", unit);
            menu.attachControl(buttonGroup);
            list.add(buttonGroup);
            index++;
        }
    }

    public static OBGroup loadWeekBar(OCM_ChildMenu menu, OBGroup weekBar) {
        OBControl workRect = menu.objectDict.get("week_bar_work_rect");
        OBControl weekBlock = menu.objectDict.get("week_bar_block");
        int maxWeek = getMaxStudyWeek();
        float startX = OB_Maths.relativePointInRectForLocation(weekBlock.position(), workRect.frame()).x;
        float blockDist = (1 - startX * 2) / (maxWeek - 1.0f);
        Map<String, OBControl> blocks = new ArrayMap<>();
        for (int i = 1; i <= maxWeek; i++) {
            OBControl blockCopy = weekBlock.copy();
            blockCopy.show();
            blockCopy.setPosition(OB_Maths.locationForRect(startX + (i - 1) * blockDist, 0.5f, workRect.frame()));
            blocks.put(String.format("week_%d", i), blockCopy);
        }

        weekBar = new OBGroup(new ArrayList<OBControl>(blocks.values()));
        weekBar.objectDict = blocks;

        return weekBar;
    }

    public static void setUpWeekBar(boolean show, boolean fill, OBGroup weekBar, Map<String, Integer> coloursDict) {
        int week = getCurrentWeek();
        if (!fill && week > getMaxStudyWeek())
            fill = true;
        if (getCurrentDay() % 7 == 0)
            week++;
        for (int i = 1; i < week; i++) {
            OBControl weekSquare = weekBar.objectDict.get(String.format("week_%d", i));
            if (weekSquare != null) {
                int fillCol = coloursDict.get(String.format("week_%d", (i % 4) + 1));
                weekSquare.setProperty("fill", fillCol);
                if (fill)
                    weekSquare.setFillColor(fillCol);
            }
        }
        weekBar.setNeedsRetexture();
        if (show)
            weekBar.show();
    }

    // child menu start events
    public static void startNewEvent(OCM_ChildMenu menu) throws Exception {
        if (menu.lastCommand == OCM_FatController.OFC_UNIT_TIMED_OUT && menu.currentBigIcon != null) {
            unitTimeOut(menu);
        } else if (isOnBackButtonClicked) {
            onBackButtonPressed(menu);
            isOnBackButtonClicked = false;
        } else if (menu.lastCommand == OCM_FatController.OFC_SESSION_NEW && menu.currentTarget == OCM_ChildMenu.TARGET_BUTTON) {
            introButton(menu);
        } else if (menu.lastCommand == OCM_FatController.OFC_SESSION_LOCKED) {
            sessionLocked(menu);
        } else if (menu.lastCommand == OCM_FatController.OFC_UNIT_FAILED) {
            unitFailed(menu);
        } else {
            if (menu.lastCommand >= 0 && menu.lastCommand != OCM_FatController.OFC_UNIT_FAILED &&
                    menu.lastUnitInstance != null && menu.lastUnitInstance.starColour > 0) {
                unitSucceed(menu);
            }
            if (!menu.communityModeActive) {
                nextStudyUnit(menu);
            } else {
                communityModeIsActive(menu);
            }
        }
    }

    public static void introButton(OCM_ChildMenu menu) throws Exception {
        menu.demo_button();
    }

    public static void sessionLocked(OCM_ChildMenu menu) {
        // demo_presenter_timeout();
    }

    public static void onBackButtonPressed(OCM_ChildMenu menu) throws Exception {
        menu.waitForSecs(0.3f);
        menu.playUnitButtonAudio(null);
    }

    public static void unitTimeOut(OCM_ChildMenu menu) throws Exception {
        menu.waitForSecs(0.3f);
        menu.playUnitButtonAudio(null);
    }

    public static void unitSucceed(OCM_ChildMenu menu) throws Exception {
        if (menu.communityModeActive) {
            menu.demo_community_star_award();
        } else {
            menu.demo_study_star_award();
        }
        menu.lastCommand = -1;
    }

    public static void unitFailed(OCM_ChildMenu menu) throws Exception {
        nextStudyUnit(menu);
    }

    public static void nextStudyUnit(OCM_ChildMenu menu) throws Exception {
        Map<String, Object> unitData = getNextUnitData();

        if (unitData.get("community") != null && (boolean) unitData.get("community")) {
            goToCommunityMode(menu);
        } else if (unitData.get("unit") != null) {
            menu.loadBigIconForUnit((OCM_MlUnit) unitData.get("unit"));
        }
        if (unitData.get("unitOrder") != null) {
            menu.lastUnitOrder = (int) unitData.get("unitOrder");
            String eventName = String.format("unit_%d", menu.lastUnitOrder);
            String demoPrefix = KCIS_FatController.getCurrentDay() > 4 ? "demo_default_" : "demo_start_";
            if (!(menu.audioAvailable(eventName) && menu.performSel(demoPrefix, eventName))) {
                menu.animateBigIconSlide();
                menu.playUnitButtonAudio("unit_default");
            }
        } else {
            menu.animateBigIconSlide();
            menu.playUnitButtonAudio("unit_default");
        }
    }

    public static void goToCommunityMode(OCM_ChildMenu menu) throws Exception {
        OBAnalyticsManager.sharedManager.enteredScreen(OBAnalytics.Screen.COMMUNITY_MODE);
        menu.communityModeActive = true;
        menu.loadIconsGridForUnits(getUnitsForGrid(), false);
        menu.setUpWeekBar(false, KCIS_FatController.getCurrentDay() % 7 != 0);

//                            joker
        menu.loadPlayZoneBox(true);
//                            loadPlayZoneBox(false);

        menu.currentTarget = OCM_ChildMenu.TARGET_COMMUNITY;
        menu.demo_grid();

        // mohammad
        KCIS_FatController.setNextGridButtonVisibility(true);
        KCIS_FatController.setPreviousGridButtonVisibility(true);
        // end
    }

    public static void communityModeIsActive(OCM_ChildMenu menu) throws Exception {
        long time = menu.setStatus(OBSectionController.STATUS_AWAITING_CLICK);
        menu.checkPlayZoneBoxStatus();
        if (menu.playZoneOpened) {
            menu.playZoneOpened = false;
            menu.demo_playzone_back(time);
        } else {
            menu.animateNextGridIconShake(time);
        }
    }
}
