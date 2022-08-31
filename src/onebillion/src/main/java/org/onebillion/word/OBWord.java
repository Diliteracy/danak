package org.onebillion.word;

import org.keepchildreninschool.danak.core.persian_letter_handler.PersianEngineWrapper;
import org.onebillion.controller.OBSectionController;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by pedroloureiro on 28/06/16.
 */
public class OBWord extends OBSyllable
{

    public List<OBSyllable> syllables;
    public String imageName;
    public String Root;
    Boolean syllablesChecked, phonemesChecked;


    public OBWord (String text)
    {
        this(text, null, null, null, null);

    }

    public OBWord (String text, String soundID)
    {
        this(text, soundID, null, null, null);
    }


    public OBWord (String text, String soundID, List<OBSyllable> syllables)
    {
        this(text, soundID, null, syllables, null);
    }


    public OBWord (String text, String soundID, List<Object> timings, List<OBSyllable> syllables, String imageName)
    {
        super(text, soundID, timings, null);
        this.syllablesChecked = false;
        this.phonemesChecked = false;
        this.syllables = (syllables == null) ? new ArrayList<OBSyllable>() : new ArrayList<OBSyllable>(syllables);
//        this.imageName = (imageName == null) ? null : (imageName.equals("true")) ? soundID : imageName;
        this.imageName = (imageName == null) ? soundID : imageName;
    }

    public OBWord (String text, String soundID, List<Object> timings, List<OBPhoneme> phonemes, List<OBSyllable> syllables, String imageName)
    {
        super(text, soundID, timings, phonemes);
        this.syllablesChecked = false;
        this.phonemesChecked = false;
        this.syllables = (syllables == null) ? new ArrayList<OBSyllable>() : new ArrayList<OBSyllable>(syllables);
//        this.imageName = (imageName == null) ? null : (imageName.equals("true")) ? soundID : imageName;
        this.imageName = (imageName == null) ? soundID : imageName;
    }


    public String ImageFileName()
    {
        if (this.imageName == null)
        {
            OBLogger.log("OBWord.MISSING IMAGE FOR WORD " + this.soundid);
        }
        return this.imageName;
    }



    public List<OBSyllable> syllables()
    {
        if (!syllablesChecked)
        {
            String partSylWordAudio = new String(soundid).replace("fc_", "fc_syl_");
            String fullpath = locationInSameDirectory(soundid, partSylWordAudio);
            if (fullpath != null)
            {
                fullpath = String.format("%s%s.%s", fullpath, partSylWordAudio, "etpa");
                List<List<Double>> sylTiming = OBUtils.getInstance().ComponentTimingsForWord(fullpath);
                //
                if (sylTiming.size() > 0)
                {
                    List timingSyllables = new ArrayList();
                    int index = 0;
                    for (OBSyllable syllable : syllables)
                    {
                        OBSyllable sylCopy = syllable.copy();
                        sylCopy.timings = (List<Object>) (Object) sylTiming.get(index);
                        sylCopy.soundid = partSylWordAudio;
                        timingSyllables.add(sylCopy);
                        index++;
                    }
                    syllables = timingSyllables;
                }
                syllablesChecked = true;
            }
        }
        return syllables;
    }

    public List<OBSyllable> syllablesPersian()
    {
        if (!syllablesChecked)
        {
            String partSylWordAudio = new String(soundid).replace("fc_", "fc_syl_");
            String fullpath = locationInSameDirectory(soundid, partSylWordAudio);
            if (fullpath != null)
            {
                fullpath = String.format("%s%s.%s", fullpath, partSylWordAudio, "etpa");
                List<List<Double>> sylTiming = OBUtils.getInstance().ComponentTimingsForWord(fullpath);
                //
                if (sylTiming.size() > 0)
                {
                    List timingSyllables = new ArrayList();
                    String reShapedText = new PersianEngineWrapper().reshape(text, false);
                    int textIndex = 0;
                    int index = 0;
                    for (OBSyllable syllable : syllables)
                    {
                        OBSyllable sylCopy = syllable.copy();
                        sylCopy.timings = (List<Object>) (Object) sylTiming.get(index);
                        sylCopy.soundid = partSylWordAudio;
                        sylCopy.text = reShapedText.substring(textIndex, textIndex + sylCopy.text.length());
                        textIndex += sylCopy.text.length();
                        timingSyllables.add(sylCopy);
                        index++;
                    }
                    syllables = timingSyllables;
                }
                syllablesChecked = true;
            }
        }
        return syllables;
    }

    public List<OBPhoneme> phonemes()
    {
        if (!phonemesChecked)
        {
            if (phonemes.size() == 0)
            {
                for (OBSyllable syllable : syllables())
                {
                    phonemes.addAll(syllable.phonemes);
                }
            }
            String partPhoWordAudio = new String(soundid).replace("fc_", "fc_let_");
            String fullpath = locationInSameDirectory(soundid, partPhoWordAudio);
            if (fullpath != null)
            {
                fullpath = String.format("%s%s.%s", fullpath, partPhoWordAudio, "etpa");
                List<List<Double>> phoTiming = OBUtils.getInstance().ComponentTimingsForWord(fullpath);
                //
                if (phoTiming.size() > 0 && phoTiming.size() >= phonemes.size())
                {
                    List timingPhonemes = new ArrayList();
                    int index = 0;
                    for (OBPhoneme phoneme : phonemes)
                    {
                        OBPhoneme phoCopy = phoneme.copy();
                        phoCopy.timings = (List<Object>) (Object) phoTiming.get(index);
                        phoCopy.soundid = partPhoWordAudio;
                        timingPhonemes.add(phoCopy);
                        index++;
                    }
                    phonemes = timingPhonemes;
                }
                phonemesChecked = true;
            }
        }
        return phonemes;
    }

    /**
     * shaheen wrote this function
     * @return phonemes made with persian letters
     * note: this function is created according to above function
     * the reason why above function is not deleted is because backward compatibility
     */
    public List<OBPhoneme> phonemesPersian()
    {
        if (!phonemesChecked)
        {
            if (phonemes.size() == 0) {
                OBSyllable mergedSyllable = new OBSyllable();
                mergedSyllable.text = "";
                for(OBSyllable syllable : syllables()) {
                    mergedSyllable.text += syllable.text;
                    mergedSyllable.phonemes.addAll(syllable.phonemes);
                }
                phonemes.addAll(reshapePhonemes(mergedSyllable.phonemes, mergedSyllable.text));
            }
            String partPhoWordAudio = soundid.replace("fc_", "fc_let_");
            String fullpath = locationInSameDirectory(soundid, partPhoWordAudio);
            if (fullpath != null)
            {
                fullpath = String.format("%s%s.%s", fullpath, partPhoWordAudio, "etpa");
                List<List<Double>> phoTiming = OBUtils.getInstance().ComponentTimingsForWord(fullpath);
                //
                if (phoTiming.size() > 0 && phoTiming.size() >= phonemes.size())
                {
                    List<OBPhoneme> timingPhonemes = new ArrayList<>();
                    int index = 0;
                    for (OBPhoneme phoneme : phonemes)
                    {
                        OBPhoneme phoCopy = phoneme.copy();
                        phoCopy.timings = (List<Object>) (Object) phoTiming.get(index);
                        phoCopy.soundid = partPhoWordAudio;
                        timingPhonemes.add(phoCopy);
                        index++;
                    }
                    phonemes = timingPhonemes;
                }
                phonemesChecked = true;
            }
        }
        return phonemes;
    }

    String[] compoundLetters = new String[]{"اُ","اِ","اَ"};

    /**
     * shaheen wrote this function
     * @param phonemes phonemes to add letters to
     * @param text unshaped text
     * @return phonemes properly with shaped text inside
     */
    private List<OBPhoneme> reshapePhonemes(List<OBPhoneme> phonemes, String text) {
        int phonemeIndex = 0, textIndex = 0;
        //check for initial compound letters
        for (String item: compoundLetters){
            if (text.startsWith(item)){
                OBPhoneme firstPhoneme = phonemes.get(0);
                firstPhoneme.text = item;
                for (int i =0;i<item.length()-1;i++)
                    phonemes.remove(1);
                textIndex+=item.length();
                phonemeIndex++;
            }
        }
        String reshapedText = new PersianEngineWrapper().reshape(text, true);
        //insert reshaped text inside phonemes
        for (; phonemeIndex < phonemes.size(); phonemeIndex++,textIndex++) {
            OBPhoneme phoneme = phonemes.get(phonemeIndex).copy();
            phoneme.text = String.valueOf(reshapedText.charAt(textIndex));
            phonemes.set(phonemeIndex,phoneme);
        }
        // check for unnecessary phonemes like space and half space to delete
        List<OBPhoneme> phonemesToRemove = new ArrayList<>();
        for (OBPhoneme phoneme:phonemes)
            if (phoneme.text.charAt(0) == '\u200c' || phoneme.text.charAt(0) == ' ')
                phonemesToRemove.add(phoneme);
        phonemes.removeAll(phonemesToRemove);
        return phonemes;
    }

    /**
     * mohammad: with phonemes = new ArrayList<>() we ignore phonemes parameter in wordcomponents.xml
     * which is necessary for sm3a and puzzle units.
     * @return correct phonemes ignoring wordcomponents.xml
     */
    public List<OBPhoneme> phonemesIgnoreWordComponents()
    {
        if (!phonemesChecked)
        {
            phonemes = new ArrayList<>();
            for (OBSyllable syllable : syllables())
            {
                phonemes.addAll(syllable.phonemes);
            }
            String partPhoWordAudio = new String(soundid).replace("fc_", "fc_let_");
            String fullpath = locationInSameDirectory(soundid, partPhoWordAudio);
            if (fullpath != null)
            {
                fullpath = String.format("%s%s.%s", fullpath, partPhoWordAudio, "etpa");
                List<List<Double>> phoTiming = OBUtils.getInstance().ComponentTimingsForWord(fullpath);
                //
                if (phoTiming.size() > 0 && phoTiming.size() >= phonemes.size())
                {
                    List timingPhonemes = new ArrayList();
                    int index = 0;
                    for (OBPhoneme phoneme : phonemes)
                    {
                        OBPhoneme phoCopy = phoneme.copy();
                        phoCopy.timings = (List<Object>) (Object) phoTiming.get(index);
                        phoCopy.soundid = partPhoWordAudio;
                        timingPhonemes.add(phoCopy);
                        index++;
                    }
                    phonemes = timingPhonemes;
                }
                phonemesChecked = true;
            }
        }
        return phonemes;
    }

    public OBWord copy()
    {
        List<OBSyllable> syllablesClone = new ArrayList<OBSyllable>();
        //
        for (OBSyllable syllable : syllables)
        {
            syllablesClone.add(syllable.copy());
        }
        return new OBWord(text, soundid, timings, syllablesClone, imageName);
    }

    public static String locationInSameDirectory(String item1,String item2)
    {
        List<String> audioExtensions = ConfigManager.getInstance().getAudioExtensions();
        String p1 = OBSectionController.getLocalPath(String.format("%s.%s", item1,  audioExtensions.get(0)));
        if (p1 == null)
        {
            return null;
        }
        String p2 = OBSectionController.getLocalPath(String.format("%s.%s",item2,  audioExtensions.get(0)));
        if (p2 == null)
        {
            return null;
        }
        if(OBUtils.getInstance().stringByDeletingLastPathComponent(p1).equals(OBUtils.getInstance().stringByDeletingLastPathComponent(p2)))
        {
            return OBUtils.getInstance().stringByDeletingLastPathComponent(p1) + "/";
        }
        else
        {
            return null;
        }
    }

}
