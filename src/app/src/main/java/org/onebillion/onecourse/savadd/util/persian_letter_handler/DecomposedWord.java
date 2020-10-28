package org.onebillion.onecourse.savadd.util.persian_letter_handler;


import static org.onebillion.onecourse.savadd.util.persian_letter_handler.PersianWREngine.ERAAB;

/**
 * @author shaheen
 * Decompose the word into two parts:
 * - simple letters with their positions
 * - Join alone with their position
 */
class DecomposedWord {
    char[] erabs;
    int[] erabPositions;
    char[] regLetters;
    int[] regLetterPosition;

    /**
     * decompose the word
     *
     * @param unshapedWord word that is not shaped yet
     */
    DecomposedWord(String unshapedWord) {
        int wordLength = unshapedWord.length();
        int erabCount = 0;
        for (int index = 0; index < wordLength; index++) {
            if (isErab(unshapedWord.charAt(index))) {
                erabCount++;
            }
        }
        erabPositions = new int[erabCount];
        erabs = new char[erabCount];
        regLetterPosition = new int[wordLength - erabCount];
        regLetters = new char[wordLength - erabCount];

        erabCount = 0;
        int letterCount = 0;
        for (int index = 0; index < unshapedWord.length(); index++) {
            if (isErab(unshapedWord.charAt(index))) {
                erabPositions[erabCount] = index;
                erabs[erabCount] = unshapedWord.charAt(index);
                erabCount++;
            } else {
                regLetterPosition[letterCount] = index;
                regLetters[letterCount] = unshapedWord.charAt(index);
                letterCount++;
            }
        }
    }

    /**
     * reconstruct the word when the reshaping has been done
     *
     * @param reshapedWord the word that is reshaped
     * @return reconstructed word
     */
    String reconstructWord(String reshapedWord) {
        char[] wordWithErabs;
        wordWithErabs = new char[reshapedWord.length() + erabs.length];
        for (int index = 0; index < regLetterPosition.length; index++)
            wordWithErabs[regLetterPosition[index]] = reshapedWord.charAt(index);
        for (int index = 0; index < erabPositions.length; index++)
            wordWithErabs[erabPositions[index]] = erabs[index];
        return new String(wordWithErabs);
    }
    /**
     * returns true if the target character is a ERAB
     *
     * @param target letter to check
     * @return whether it's a ERAB or not
     */
    private boolean isErab(char target) {

        for (char c : ERAAB) {
            //Check if the character equals the target character
            if (c == target)
                //Get the number of Forms that the character has
                return true;
        }
        return false;
    }
}
