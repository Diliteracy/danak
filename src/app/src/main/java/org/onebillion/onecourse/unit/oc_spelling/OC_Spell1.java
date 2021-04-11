package org.onebillion.onecourse.unit.oc_spelling;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.widget.*;
import org.onebillion.onecourse.core.utils.*;

import java.util.Arrays;

/**
 * Created by alan on 13/12/17.
 */

public class OC_Spell1 extends OC_Spell
{
    public void setSceneb()
    {
    }

    public void setScenec()
    {
        reminderAudio = currentAudio("PROMPT.REMINDER");
    }

    public void demoa() throws Exception
    {
        setStatus(STATUS_DOING_DEMO);
        waitForSecs(0.3f);
        playAudioQueuedScene("DEMO",true);
        waitForSecs(0.4f);
        if(showPic)
        {
            showPic();
            waitForSecs(0.4f);
        }
        showWordAndSpeak(currWordID);
        waitForSecs(0.4f);
        flyWordToBottom();
        highlightLetter(letterIdx);
        waitForSecs(0.4f);
        nextScene();
    }
    public void demob() throws Exception
    {
        setStatus(STATUS_DOING_DEMO);
        RectF botrect = objectDict.get("bottomrect") .frame();
        PointF destpt = new PointF(rightMostLabelX()  + botrect.width() / 2f,botrect.centerY());
        PointF startpt = pointForDestPoint(destpt,45);
        loadPointerStartPoint(startpt,destpt);
        movePointerToPoint(destpt,-1,true);
        waitForSecs(0.3f);
        playAudioQueuedScene("DEMO",true);
        waitForSecs(0.4f);

        //shaheen: need index
        //        for(OBLabel sl : staticLabels)

        //shaheen: needed for initial letter handling
        int offset = 0;
        //end
        for (int i = 0; i < staticLabels.size(); i++) {
            OBLabel sl = staticLabels.get(i);
            //end
            String tx = sl.text();
            OBLabel targetlab = candidateLabelWithText(tx);
            movePointerToPoint(OB_Maths.locationForRect(0.5f, 0.7f, targetlab.frame()),-1,true);
            waitForSecs(0.2f);
            moveObjects(Arrays.asList(targetlab,thePointer),sl.position(),-0.7f, OBAnim.ANIM_EASE_IN_EASE_OUT);
            playSfxAudio("letterin",false);
            movePointerForwards(applyGraphicScale(-100),-1);
            waitSFX();
            waitForSecs(0.2f);
            if(letterAudio != OCSP_LETTER_AUDIO_NONE)
            {
                int col = targetlab.colour();
                targetlab.setColour(Color.RED);
                //shaheen: we have to use normal text for playing audio
                //                playLetterAudio(sl.text() );
                char c = normalText.charAt(i + offset);
                if (c == '\u200c' || c == ' ') {
                    offset++;
                    c = normalText.charAt(i + offset);
                }
                String soundToPlay = String.valueOf(c);
                if (!wordPhonemes.isEmpty() && !doPhonemesHaveEin(wordPhonemes)){
                    soundToPlay=wordPhonemes.get(i).text;
//                    offset++;
                }else
                if (i==0) {
                    for (String compoundLetter : compoundLetters)
                        if (normalText.startsWith(compoundLetter)) {
                            soundToPlay = compoundLetter;
                            offset = compoundLetter.length() - 1;
                        }
                }
                playLetterAudio(soundToPlay);
                //end
                waitForSecs(0.2f);
                waitAudio();
                targetlab.setColour(col);
                waitForSecs(0.2f);
            }

            highlightLetter(++letterIdx);
            waitForSecs(0.4f);
        }

        speakWord(currWordID);
        waitForSecs(0.3f);
        thePointer.hide();
        waitForSecs(0.3f);
        flyWordToBottom();
        letterIdx = 0;
        highlightLetter(letterIdx);
        waitForSecs(0.4f);
        playAudioQueuedScene("DEMO2",true);
        nextScene();
    }

    //shaheen: initial letter problem
    String[] compoundLetters = new String[]{"او","خوا","ای","اُ","اِ","اَ"};
    //end


    public void blendWord()
    {

    }
}
