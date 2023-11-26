package org.danakapp.danak.core.persian_letter_handler;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class is the main class that is responsible for Reshaping Persian Sentences and Text
 * Utilities Class to make it easier to deal with PersianWREngine Class
 * Wrapper for PersianWREngine class
 *
 * @author shaheen
 */
public class PersianEngineWrapper {
    /**
     * Helper function is to check if the character passed, is Persian
     *
     * @param target The Character to check Against
     * @return true if the Character is in Persian letter, otherwise returns false
     */
    private static boolean isPersianCharacter(char target) {
        //Iterate over the 36 Characters in PERSIAN_GLYPHS Matrix
        //Check if the target Character exist in PERSIAN_GLYPHS Matrix
        for (int i = 0; i < PersianWREngine.PERSIAN_GLYPHS.length; i++)
            if (PersianWREngine.PERSIAN_GLYPHS[i][0] == target)
                return true;
        //Check if the target Character exist in Persian Matrix
        for (int i = 0; i < PersianWREngine.ERAAB.length; i++)
            if (PersianWREngine.ERAAB[i] == target)
                return true;
        return false;
    }

    /**
     * Helper function to split Sentence By Space
     *
     * @param sentence the Sentence to Split into Array of Words
     * @return Array Of words
     */
    private static String[] getWords(String sentence) {
        return sentence != null ? sentence.split("\\s") : new String[0];
    }

    /**
     * Helper function to check if the word has Persian Letters
     *
     * @param word The to check Against
     * @return true if the word has Persian letters, false otherwise
     */
    public static boolean hasPersianLetters(String word) {
        //Iterate over the word to check all the word's letters
        char[] wordChars = word.toCharArray();
        for (int i = 0; i < word.length(); i++) {
            if (isPersianCharacter(wordChars[i]))
                return true;
        }
        return false;
    }

    /**
     * Helper function to check if the word is all Persian Word
     *
     * @param word The word to check against
     * @return true if the word is Persian Word, false otherwise
     */
    public static boolean isPersianWord(String word) {
        //Iterate over the Word letters
        for (int i = 0; i < word.length(); i++)
            if (!isPersianCharacter(word.charAt(i)))
                return false;
        return true;
    }

    /**
     * Helper function to split the Mixed Word into words with only Persian, and English Words
     *
     * @param word The Mixed Word
     * @return The Array of the Words of each Word may exist inside that word
     */
    private static String[] getWordsFromMixedWord(String word) {
        //The return result of words
        List<String> finalWords = new ArrayList<>();
        //Temp word to hold the current word
        String tempWord = "";
        //Iterate over the Word Length
        for (int i = 0; i < word.length(); i++) {
            //Check if the Character is Persian Character
            if (isPersianCharacter(word.charAt(i)))
                if (!tempWord.equals("") && !isPersianWord(tempWord)) {
                    //add the Word into the Array
                    finalWords.add(tempWord);
                    //initiate the tempWord again
                    tempWord = "" + word.charAt(i);
                } else {
                    //Not to add the tempWord, but to add the character to the rest of the characters
                    tempWord += word.charAt(i);
                }
            else if (!tempWord.equals("") && isPersianWord(tempWord)) {
                //add the Word into the Array
                finalWords.add(tempWord);
                //initiate the tempWord again
                tempWord = "" + word.charAt(i);
            } else {
                //Not to add the tempWord, but to add the character to the rest of the characters
                tempWord += word.charAt(i);
            }
        }
        // add remaining tempWord to finalWords
        if (!tempWord.equals("")) finalWords.add(tempWord);
        String[] theWords = new String[finalWords.size()];
        theWords = (String[]) finalWords.toArray(theWords);
        return theWords;
    }

    Map<Character, Character> erabEquiv = new HashMap<Character, Character>() {{
        put('\u064f', '\uFE79');//damma
        put('\u0650', '\uFE7B');//kasra
        put('\u064e', '\uFE77');//fatha

    }};

    public String reshape(String input, boolean shouldErabBeUnderscore) {
        if (input == null || input.isEmpty()) return null;//check if input is empty
        String reshapedText = reshape(input);
        if (!shouldErabBeUnderscore) return reshapedText;//in case you want regular one
        StringBuilder res = new StringBuilder(reshapedText);
        for (int i = 0; i < res.length(); i++) {//iterate and replace regular erab with underscore version
            Character equiv = erabEquiv.get(res.charAt(i));
            if (equiv != null) res.setCharAt(i, equiv);
        }
        return res.toString();
    }

    public String reshapeErab(String input) {
        if (input == null || input.isEmpty()) return null;//check if input is empty
        StringBuilder res = new StringBuilder(input);
        for (int i = 0; i < res.length(); i++) {//iterate and replace regular erab with underscore version
            Character equiv = erabEquiv.get(res.charAt(i));
            if (equiv != null) res.setCharAt(i, equiv);
        }
        return res.toString();
    }

    public String reshapeRime(String input, boolean shouldErabBeUnderscore) {
        if (input == null || input.isEmpty()) return null;//check if input is empty
        if (!shouldErabBeUnderscore) return input;//in case you want regular one
        StringBuilder res = new StringBuilder(input);
        for (int i = 0; i < res.length(); i++) {//iterate and replace regular erab with underscore version
            Character equiv = erabEquiv.get(res.charAt(i));
            if (equiv != null) res.setCharAt(i, equiv);
        }
        return res.toString();
    }

    public String reshape(String allText) {
        StringBuilder result = new StringBuilder();
        String[] sentences = allText.split("\n");
        for (int i = 0; i < sentences.length; i++) {
            result.append(reshapeSentence(sentences[i]));
            // don't append the line feed to the final sentence
            if (i < sentences.length - 1) {
                result.append("\n");
            }
        }
        return result.toString();
    }

    /**
     * The Main Reshaping Function to be Used in Android Program
     *
     * @return the Reshaped Text
     */
    public static String reshapeSentence(String sentence) {
        //get the Words from the Text
        String[] words = getWords(sentence);

        //prepare the Reshaped Text
        StringBuilder reshapedText = new StringBuilder("");

        //Iterate over the Words
        for (int i = 0; i < words.length; i++) {

            //Check if the Word has Persian Letters
            if (hasPersianLetters(words[i])) {

                //Check if the Whole word is Persian
                if (isPersianWord(words[i])) {

                    //Initiate the persianWREngine functionality
                    PersianWREngine persianWREngine = new PersianWREngine(words[i]);


                    //Append the Reshaped Persian Word to the Reshaped Whole Text
                    reshapedText.append(persianWREngine.getReshapedWord());
                } else { //The word has Persian Letters, but its not an Persian Word, its a mixed word

                    //Extract words from the words (split Persian, and English)
                    String[] mixedWords = getWordsFromMixedWord(words[i]);

                    //iterate over mixed Words
                    for (String mixedWord : mixedWords) {

                        //Initiate the persianWREngine functionality
                        PersianWREngine persianWREngine = new PersianWREngine(mixedWord);

                        //Append the Reshaped Persian Word to the Reshaped Whole Text
                        reshapedText.append(persianWREngine.getReshapedWord());
                    }
                }
            } else {//The word doesn't have any Persian Letters

                //Just append the word to the whole reshaped Text
                reshapedText.append(words[i]);
            }

            // don't append the space to the final word
            if (i < words.length - 1) {
                //Append the space to separate between words
                reshapedText.append(" ");
            }
        }

        //return the final reshaped whole text
        return reshapedText.toString();
    }
}

