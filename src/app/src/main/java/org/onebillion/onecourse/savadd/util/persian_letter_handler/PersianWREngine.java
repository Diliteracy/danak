package org.onebillion.onecourse.savadd.util.persian_letter_handler;

/**
 * @author shaheen
 */
public class PersianWREngine {
    /**
     * The reshaped Word String
     */
    private String _returnString = "";


    /**
     * The Reshaped Word
     *
     * @return reshaped Word
     */
    public String getReshapedWord() {

        return _returnString;
    }


    public static char[] ERAAB = {
            '\u0600', '\u0601', '\u0602', '\u0603', '\u0606', '\u0607', '\u0608', '\u0609', '\u060A', '\u060B', '\u060D', '\u060E',
            '\u0610', '\u0611', '\u0612', '\u0613', '\u0614', '\u0615', '\u0616', '\u0617', '\u0618', '\u0619', '\u061A', '\u061B', '\u061E', '\u061F',
            '\u0621',
            '\u063B', '\u063C', '\u063D', '\u063E', '\u063F',
            '\u0640', '\u064B', '\u064C', '\u064D', '\u064E', '\u064F',
            '\u0650', '\u0651', '\u0652', '\u0653', '\u0654', '\u0655', '\u0656', '\u0657', '\u0658', '\u0659', '\u065A', '\u065B', '\u065C', '\u065D', '\u065E',
            '\u0660', '\u066A', '\u066B', '\u066C', '\u066F', '\u0670', '\u0672',
            '\u06D4', '\u06D5', '\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC', '\u06DF',
            '\u06E0', '\u06E1', '\u06E2', '\u06E3', '\u06E4', '\u06E5', '\u06E6', '\u06E7', '\u06E8', '\u06E9', '\u06EA', '\u06EB', '\u06EC', '\u06ED', '\u06EE', '\u06EF',
            '\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC', '\u06DD', '\u06DE', '\u06DF',
            '\u06F0', '\u06FD',
            '\uFE70', '\uFE71', '\uFE72', '\uFE73', '\uFE74', '\uFE75', '\uFE76', '\uFE77', '\uFE78', '\uFE79', '\uFE7A', '\uFE7B', '\uFE7C', '\uFE7D', '\uFE7E', '\uFE7F',
            '\uFC5E', '\uFC5F', '\uFC60', '\uFC61', '\uFC62', '\uFC63'
    };


    public static char[][] PERSIAN_GLYPHS =
            {{'\u0622', '\uFE81', '\uFE81', '\uFE82', '\uFE82', 2},
                    {'\u0623', '\uFE83', '\uFE83', '\uFE84', '\uFE84', 2},
                    {'\u0624', '\uFE85', '\uFE85', '\uFE86', '\uFE86', 2},
                    {'\u0625', '\uFE87', '\uFE87', '\uFE88', '\uFE88', 2},
                    {'\u0626', '\uFE89', '\uFE8B', '\uFE8C', '\uFE8A', 4},
                    {'\u0627', '\u0627', '\u0627', '\uFE8E', '\uFE8E', 2},
                    {'\u0628', '\uFE8F', '\uFE91', '\uFE92', '\uFE90', 4},
                    {'\u0629', '\uFE93', '\uFE93', '\uFE94', '\uFE94', 2},
                    {'\u062A', '\uFE95', '\uFE97', '\uFE98', '\uFE96', 4},
                    {'\u062B', '\uFE99', '\uFE9B', '\uFE9C', '\uFE9A', 4},
                    {'\u062C', '\uFE9D', '\uFE9F', '\uFEA0', '\uFE9E', 4},
                    {'\u067E', '\uFB56', '\uFB58', '\uFB59', '\uFB57', 4},//پ
                    {'\u0686', '\uFB7A', '\uFB7C', '\uFB7D', '\uFB7B', 4},//چ
                    {'\u062D', '\uFEA1', '\uFEA3', '\uFEA4', '\uFEA2', 4},
                    {'\u062E', '\uFEA5', '\uFEA7', '\uFEA8', '\uFEA6', 4},
                    {'\u062F', '\uFEA9', '\uFEA9', '\uFEAA', '\uFEAA', 2},
                    {'\u0630', '\uFEAB', '\uFEAB', '\uFEAC', '\uFEAC', 2},
                    {'\u0631', '\uFEAD', '\uFEAD', '\uFEAE', '\uFEAE', 2},
                    {'\u0632', '\uFEAF', '\uFEAF', '\uFEB0', '\uFEB0', 2},
                    {'\u0633', '\uFEB1', '\uFEB3', '\uFEB4', '\uFEB2', 4},
                    {'\u0634', '\uFEB5', '\uFEB7', '\uFEB8', '\uFEB6', 4},
                    {'\u0635', '\uFEB9', '\uFEBB', '\uFEBC', '\uFEBA', 4},
                    {'\u0636', '\uFEBD', '\uFEBF', '\uFEC0', '\uFEBE', 4},
                    {'\u0637', '\uFEC1', '\uFEC3', '\uFEC4', '\uFEC2', 4},//ط
                    {'\u0638', '\uFEC5', '\uFEC7', '\uFEC8', '\uFEC6', 4},
                    {'\u0639', '\uFEC9', '\uFECB', '\uFECC', '\uFECA', 4},
                    {'\u063A', '\uFECD', '\uFECF', '\uFED0', '\uFECE', 4},
                    {'\u0641', '\uFED1', '\uFED3', '\uFED4', '\uFED2', 4},
                    {'\u0642', '\uFED5', '\uFED7', '\uFED8', '\uFED6', 4},
                    {'\u0643', '\uFED9', '\uFEDB', '\uFEDC', '\uFEDA', 4},
                    {'\u0644', '\uFEDD', '\uFEDF', '\uFEE0', '\uFEDE', 4},//ل
                    {'\u0645', '\uFEE1', '\uFEE3', '\uFEE4', '\uFEE2', 4},
                    {'\u0646', '\uFEE5', '\uFEE7', '\uFEE8', '\uFEE6', 4},
                    {'\u0647', '\u0647', '\uFEEB', '\uFEEC', '\uFEEA', 4},
                    {'\u0648', '\uFEED', '\uFEED', '\uFEEE', '\uFEEE', 2},
                    {'\u0649', '\uFEEF', '\uFEEF', '\uFEF0', '\uFEF0', 2},
                    {'\u0671', '\u0671', '\u0671', '\uFB51', '\uFB51', 2},
                    {'\u064A', '\uFEF1', '\uFEF3', '\uFEF4', '\uFEF2', 4},
                    {'\u0698', '\uFB8A', '\uFB8A', '\uFB8B', '\uFB8B', 2},//ژ
                    {'\u06CC', '\uFBFC', '\uFBFE', '\uFBFF', '\uFBFD', 4},//ی
                    {'\u066E', '\uFBE4', '\uFBE8', '\uFBE9', '\uFBE5', 4},
                    {'\u0671', '\u0671', '\u0671', '\uFB51', '\uFB51', 2},
                    {'\u06AA', '\uFB8E', '\uFB90', '\uFB91', '\uFB8F', 4},
                    {'\u06A9', '\uFB8E', '\uFB90', '\uFB91', '\uFB8F', 4},
                    {'\u06AF', '\uFB92', '\uFB94', '\uFB95', '\uFB93', 4},//گ
                    {'\u06C1', '\uFBA6', '\uFBA8', '\uFBA9', '\uFBA7', 4},
                    {'\u06E4', '\u06E4', '\u06E4', '\u06E4', '\uFEEE', 2}
            };


    /**
     * Searching for the letter and Get the right shape for the character depends on the location specified
     *
     * @param target   The character that needs to get its form
     * @param location The location of the Form letter
     * @return The letter with its right shape
     */
    private char getReshapedGlyph(char target, int location) {
        for (char[] persianGlyph : PERSIAN_GLYPHS) {
            //Check if the character equals the target character
            if (persianGlyph[0] == target) {
                //Get the right shape for the character, depends on the location
                return persianGlyph[location];
            }
        }
        //get the same character, If not found in the PERSIAN_GLYPHS Matrix
        return target;
    }

    /**
     * Define which Character Type is This, that has 2,3 or 4 Forms variation?
     *
     * @param target The character, that needed
     * @return the integer number indicated the Number of forms the Character has, return 2 otherwise
     */
    private int getGlyphType(char target) {
        //Iterate over the 36 characters in the PERSIAN_GLYPHS Matrix
        for (char[] persianGlyph : PERSIAN_GLYPHS) {
            //Check if the character equals the target character
            if (persianGlyph[0] == target)
                //Get the number of Forms that the character has
                return persianGlyph[5];
        }
        //Return the number 2 Otherwise
        return 2;
    }

    /**
     * Constructor of the Class
     *
     * @param unshapedWord The unShaped Word
     */
    public PersianWREngine(String unshapedWord) {
        DecomposedWord decomposedWord = new DecomposedWord(unshapedWord);
        if (decomposedWord.regLetters.length > 0) {
            _returnString = segmentIt(new String(decomposedWord.regLetters));
        }
        _returnString = decomposedWord.reconstructWord(_returnString);
    }

    /**
     * @param unshapedWord The unReshaped Word to Reshape
     * @return The Reshaped Word
     */
    public String segmentIt(String unshapedWord) {
        //The reshaped Word to Return
        StringBuilder reshapedWord = new StringBuilder("");
        int wordLength = unshapedWord.length();
        //The Word Letters
        char[] wordLetters = new char[wordLength];
        //Copy the unreshapedWord to the WordLetters Character Array
        unshapedWord.getChars(0, wordLength, wordLetters, 0);
        //for the first letter
        reshapedWord.append(getReshapedGlyph(wordLetters[0], 2));//2 is the Form when the Letter is at the start of the word
        //iteration from the second till the second to last
        for (int i = 1; i < wordLength - 1; i++) {
            int beforeLast = i - 1;
            //Check if the Letter Before Last has only 2 Forms, for the current Letter to be as a start for a new Word!
            if (getGlyphType(wordLetters[beforeLast]) == 2) { //checking if it's only has 2 shapes
                //If the letter has only 2 shapes, then it doesn't matter which position it is, It'll be always the second form
                reshapedWord.append(getReshapedGlyph(wordLetters[i], 2));
            } else {
                //Then it should be in the middle which should be placed in its right form [3]
                reshapedWord.append(getReshapedGlyph(wordLetters[i], 3));
            }
        }
        //check for the last letter Before last has 2 forms, that means that the last Letter will be alone.
        if (wordLength >= 2) {
            if (getGlyphType(wordLetters[wordLength - 2]) == 2) {
                //If the letter has only 2 shapes, then it doesnt matter which position it is, It'll be always the second form
                reshapedWord.append(getReshapedGlyph(wordLetters[wordLength - 1], 1));
            } else {
                //Put the right form of the character, 4 for the last letter in the word
                reshapedWord.append(getReshapedGlyph(wordLetters[wordLength - 1], 4));
            }
        }
        //Return the ReshapedWord
        return reshapedWord.toString();
    }

}