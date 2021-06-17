package org.onebillion.onecourse.unit.oc_segblend;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.SpannableString;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.media.OBAudioManager;
import org.onebillion.onecourse.core.model.OBFont;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.core.word.OBPhoneme;
import org.onebillion.onecourse.core.word.OBSyllable;
import org.onebillion.onecourse.core.word.OBWord;
import org.onebillion.onecourse.unit.oc_lettersandsounds.OC_Wordcontroller;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
/**
 * Created by alan on 15/01/2018.
 */

public class OC_Segblend3 extends OC_Wordcontroller
{
    boolean syllableMode;
    List<String>words;
    List<OBPhoneme>components;
    Map wordDict;
    float textSize;
    PointF centrePos;
    OBGroup button;
    OBFont font;
    boolean showPic;
    OBImage image;
    List<Float>leftOffsets;
    OBLabel mainLabel;
    List<OBLabel>wordLabels;
    OBWord currReadingWord;
    String currWord;
    List controlsToDestroy;

    public void miscSetUp()
    {
        wordDict = OBUtils.LoadWordComponentsXML(true);
        showPic = OBUtils.coalesce(parameters.get("showpic") , "true").equals("true");
        textSize = Float.parseFloat(OBUtils.coalesce(eventAttributes.get("textsize") , "82"));
        String ws = parameters.get("words");
        words = Arrays.asList(ws.split(","));
        currNo = 0;
        centrePos = objectDict.get("textrect").position();
        syllableMode = OBUtils.coalesce(parameters.get("mode") , "pho").startsWith("syl");
        button =(OBGroup) objectDict.get("button");
        font = OBUtils.StandardReadingFontOfSize(textSize);
        controlsToDestroy = new ArrayList<>();
    }

    public void prepare()
    {
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        miscSetUp();
        events = new ArrayList(Arrays.asList("b,c,d".split(",")));
        while(events.size() < words.size())
            events.add(events.get(events.size()-1));
        while(events.size() > words.size())
            events.remove(events.size()-1);
        events.add(0,"a");
        doVisual(currentEvent());
    }

    public void doMainXX() throws Exception
    {
        setReplayAudio((List)currentAudio("PROMPT.REPEAT"));
        if(!buttonActive())
        {
            setButtonActive();
            playSfxAudio("buttonactive",true);
            waitForSecs(0.1f);
        }
        List audio = currentAudio("PROMPT");
        playAudioQueued(audio,false);
    }

    public void flashButton(long sttime)
    {
        long token = -1;
        try
        {
            token = takeSequenceLockInterrupt(true);
            if(token == sequenceToken)
            {
                for(int i = 0;i < 3 && sttime == statusTime;i++)
                {
                    checkSequenceToken(token);
                    waitForSecs(0.3f);
                    checkSequenceToken(token);
                    setButtonSelected();
                    waitForSecs(0.3f);
                    setButtonActive();
                }
            }
        }
        catch(Exception exception)
        {
        }
        setButtonActive();
        sequenceLock.unlock();
    }

    public void reprompt(final long sttime)
    {
        if(sttime == statusTime)
            reprompt(sttime,null,6, new OBUtils.RunLambda()
            {
                @Override
                public void run() throws Exception
                {
                    if(sttime == statusTime)
                    {
                        flashButton(sttime);
                        reprompt(sttime);
                    }
                }
            });
    }

    public void doReminder() throws Exception
    {
        long sttime = statusTime;
        waitForSecs(0.2f);
        waitAudio();
        reprompt(sttime);
    }

    public void endBody()
    {
        try
        {
            doReminder();
        }
        catch(Exception e)
        {

        }
    }

    public List layOutComponents(List<OBPhoneme> comps,OBLabel mLabel,OBFont font)
    {
        List<Float> rights = new ArrayList<>();
        String text = mLabel.text();
        int cumlength = 0;
        for(int i = 0;i < comps.size();i++)
        {
            cumlength += comps.get(i).text.length();
            String subtx = text.substring(0,cumlength);
            //Shaheen: Persian text bounding
            RectF r = boundingBoxForText(subtx,font.typeFace,font.size);
            float f = r.width();
            rights.add(f);
        }
        List labs = new ArrayList<>();
        int idx = 0,i = 0;
        List syllableLefts = new ArrayList<>();
        for(OBPhoneme phoneme : comps)
        {
            OBLabel l = new OBLabel(phoneme.text,font);
            l.setColour(Color.BLACK);
            l.setPosition(mLabel.position());
            if (i == 0)
                syllableLefts.add(0f);
            else
                syllableLefts.add(rights.get(i-1));
            l.setRight(mLabel.left() + rights.get(i));
            l.setProperty("origpos",new PointF(l.position().x,l.position().y));
            labs.add(l);
            attachControl(l);
            i++;
        }
        leftOffsets = syllableLefts;
        Collections.reverse(labs);
        return labs;
    }

    /**
     * Shaheen:created for persian text bounding
     * persian text bounding needs to be in reversed order instead
     */
    public RectF boundingBoxForPersianText(String tx, Typeface ty, float textsize)
    {
        TextPaint tp = new TextPaint();
        tp.setTextSize(textsize);
        tp.setTypeface(ty);
        tp.setColor(Color.BLACK);
        SpannableString ss = new SpannableString(tx);
        StaticLayout sl = new StaticLayout(ss,tp,4000, Layout.Alignment.ALIGN_OPPOSITE,1,0,false);
        return new RectF(0,0,sl.getLineRight(0),sl.getLineBottom(0));
    }

    public void setUpMainLabel(String tx)
    {
        if(mainLabel != null)
            detachControl(mainLabel);
        OBFont font = OBUtils.StandardReadingFontOfSize(textSize);
        mainLabel = new OBLabel(tx,font);
        mainLabel.setColour(Color.BLACK);
        //Shaheen: persian text bounding
        RectF bb = boundingBoxForPersianText(mainLabel.text(),font.typeFace,font.size);
        float h = bb.height() + bb.top;
        mainLabel.setAnchorPoint(new PointF(0.5f, h / mainLabel.bounds().height()));
        mainLabel.setPosition(centrePos);
        attachControl(mainLabel);
        mainLabel.hide();
    }

    public void setSceneXX(String scene)
    {
        setUpScene();
    }

    public void setUpScene()
    {
        if(image != null)
        {
            controlsToDestroy.add(image);
            image = null;
        }
        if (wordLabels != null)
            controlsToDestroy.addAll(wordLabels);

        String wordid = words.get(currNo);
        currReadingWord = (OBWord) wordDict.get(wordid);
        currWord = currReadingWord.text;
        if(syllableMode)
            components = (List)currReadingWord.syllablesPersian();
        else
            components = currReadingWord.phonemesPersian();


        if(showPic)
        {
            OBWord word = (OBWord) wordDict.get(words.get(currNo));
            OBImage im = loadImageWithName(word.imageName,new PointF(0, 0),boundsf(),false);
            if(im != null)
            {
                OBControl picbox = objectDict.get("picrect");
                im.setPosition(picbox.position());
                im.setScale(picbox.height() / im.height());
                im.setZPosition(12);
                im.setBackgroundColor(Color.WHITE);
                attachControl(im);
            }
            image = im;
            if (image != null)
                image.hide();
        }
        setUpMainLabel(currWord);
        wordLabels = layOutComponents(components,mainLabel,OBUtils.StandardReadingFontOfSize(textSize));
        for(OBLabel l : wordLabels)
            l.hide();
    }


    public void setButtonActive()
    {
        lockScreen();
        button.setOpacity(1.0f);
        button.objectDict.get("selected").hide();
        button.objectDict.get("active").show();
        unlockScreen();
    }

    public void setButtonInactive()
    {
        lockScreen();
        button.setOpacity(0.6f);
        button.objectDict.get("selected").hide();
        button.objectDict.get("active").show();
        unlockScreen();
    }

    public void setButtonSelected()
    {
        lockScreen();
        button.setOpacity(1.0f);
        button.objectDict.get("selected").show();
        button.objectDict.get("active").hide();
        unlockScreen();
    }

    public boolean buttonActive()
    {
        return button.opacity() == 1.0 && button.objectDict.get("selected").hidden();
    }

    public void setScenea()
    {
    }

    public void demoa() throws Exception
    {
        PointF destpt = OB_Maths.locationForRect(new PointF(0.5f, 0.66f) , bounds());
        PointF startpt = new PointF(destpt.x,0);
        startpt.y = (bounds() .height() + applyGraphicScale(8));
        loadPointerStartPoint(startpt,destpt);

        movePointerToPoint(destpt,-1,true);

        playAudioQueuedScene("DEMO",true);
        waitForSecs(0.3f);

        destpt = OB_Maths.locationForRect(new PointF(0.5f, 1.5f) , button.frame());
        movePointerToPoint(destpt,-1,true);
        waitForSecs(0.2f);
        playAudioQueuedSceneIndex(currentEvent(),"DEMO2",0,true);
        destpt.y = (0.9f * bounds() .height());
        movePointerToPoint(destpt,-1,true);
        waitForSecs(0.2f);
        playAudioQueuedSceneIndex(currentEvent(),"DEMO2",1,true);

        waitForSecs(0.3f);

        thePointer.hide();
        nextScene();
    }


    public void segmentComponents(final List<OBLabel> componentLabels,final List<Float> lftOffsets,final OBLabel wholeLabel) throws Exception
    {
        final float normalWidth = wholeLabel.width();
        final float maxgap = 0.46f * textSize;

        OBAnimationGroup.runAnims(Arrays.asList((OBAnim)new OBAnimBlock()
                {
                    @Override
                    public void runAnimBlock(float frac)
                    {
                        float gap = maxgap * frac;
                        float thisWidth = normalWidth +(components.size() - 1) * gap;
                        float left = wholeLabel.position().x - thisWidth / 2;
                        List<Float> rights = new ArrayList<>();
                        for(int i = 0;i < components.size();i++)
                        {
                            OBLabel l = componentLabels.get(i);
//                            l.setLeft(left + lftOffsets.get(i).floatValue() + gap * i);
//                            rights.add(calculateRight(i,mainLabel,componentLabels));
                            l.setLeft(calculateLeft(i,mainLabel,componentLabels));
                        }

                    }
                }
        ),0.6f,true,OBAnim.ANIM_EASE_IN_EASE_OUT,null);

    }

    /**
     * shaheen wrote this function
     * @param index where are we?
     * @param mainLabel a reference for left of zero ground list
     * @param addedLabels labels that are added until now
     * @return the amount of right a label should go
     */
    private float calculateLeft(int index, OBLabel mainLabel, List<OBLabel> addedLabels) {
        if (index == 0)
            return mainLabel.left();
        OBLabel label = addedLabels.get(index - 1);
        return label.left() + (label.width() + 5);
    }

    public void joinComponents(final List<OBLabel> componentLabels,final List<Float> lftOffsets,final OBLabel wholeLabel) throws Exception
    {
//        final float normalWidth = wholeLabel.width();
//        final float maxgap = 0.46f * textSize;
//
//        OBAnimationGroup.runAnims(Arrays.asList((OBAnim)new OBAnimBlock()
//                {
//                    @Override
//                    public void runAnimBlock(float frac)
//                    {
//                        float gap = maxgap *(1 - frac);
//                        float thisWidth = normalWidth +(components.size() - 1) * gap;
//                        float left = wholeLabel.position().x - thisWidth / 2;
//                        for(int i = 0;i < components.size();i++)
//                        {
//                            OBLabel l = componentLabels.get(i);
//                            //Shaheen: removed unnecessary unboxing
//                            l.setLeft(left + leftOffsets.get(i) + gap * i);
//                        }
//                    }
//                }
//        ),0.6f,true,OBAnim.ANIM_EASE_IN_EASE_OUT,null);
        for(OBLabel item:componentLabels) item.hide();
        wholeLabel.show();
    }

    public void highlightAndSpeakWord() throws Exception
    {
        lockScreen();

        //Shaheen: For highlighting main label instead of each letter
        highlightLabel(mainLabel,true);
        unlockScreen();
        playAudioQueued((List)Arrays.asList(words.get(currNo)),false);
        waitForSecs(0.7f);
        lockScreen();
        //Shaheen: For highlighting main label instead of each letter
        highlightLabel(mainLabel,false);
        unlockScreen();
    }

    public void showThings() throws Exception
    {
        if(controlsToDestroy.size() > 0)
        {
            lockScreen();
            detachControls(controlsToDestroy);
            unlockScreen();
            playSfxAudio("alloff",true);
            controlsToDestroy.clear();
            waitForSecs(0.4f);
        }
        if(image != null)
        {
            image.show();
            playSfxAudio("picon",true);
            waitForSecs(0.4f);
        }
        lockScreen();
        //Shaheen: we need labels in reverse order
        List<OBLabel> tempLabels = new ArrayList<OBLabel>(wordLabels);
        Collections.reverse(tempLabels);
        mainLabel.setTop(tempLabels.get(0).top());
        mainLabel.show();
        unlockScreen();
        playSfxAudio("wordon",true);
        waitForSecs(0.4f);
        highlightAndSpeakWord();
        waitForSecs(0.7f);
        //Shaheen: we need to hide main label and show each letter instead
        mainLabel.hide();
        for(OBLabel item: tempLabels){
            item.show();
        }
        playSfxAudio("segment",false);

        segmentComponents(wordLabels,leftOffsets,mainLabel);
        String infix = syllableMode?"_syl_":"_let_";
        String fileName = words.get(currNo).replaceFirst("_",infix);
        if(!syllableMode && OBAudioManager.audioManager.getAudioPath(fileName) == null)
        {
            List<String>phs = new ArrayList<>();
            for(OBSyllable syl : currReadingWord.syllables)
                for(OBPhoneme obp : syl.phonemes)
                    phs.add(obp.soundid);
            highlightAndSpeakIndividualPhonemes(wordLabels,phs);
        }
        else//Shaheen: we need to pass in reversed array
            highlightAndSpeakComponents(tempLabels,words.get(currNo),currReadingWord.text,fileName);
        waitForSecs(0.5f);
        playAudio("blend");
        joinComponents(wordLabels,leftOffsets,mainLabel);
        waitForSecs(0.6f);
        highlightAndSpeakWord();
        waitForSecs(0.8f);
    }


    public void checkTarget(OBControl targ,PointF pt)
    {
        setStatus(STATUS_CHECKING);
        try
        {
            takeSequenceLockInterrupt(true);
            sequenceLock.unlock();
            playSfxAudio("touchbutton",false);
            setButtonSelected();
            waitForSecs(0.1f);
            waitSFX();
            OBUtils.runOnOtherThreadDelayed(0.4f,new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    setButtonInactive();
                }
            });
            showThings();
            currNo++;
            nextScene();
        }
        catch(Exception exception)
        {
        }

    }


    public Object findTarget(PointF pt)
    {
        OBControl c = finger(-1,2,Arrays.asList((OBControl)button),pt);
        return c;
    }

    public void touchDownAtPoint(final PointF pt,View v)
    {
        if(status() == STATUS_AWAITING_CLICK)
        {
            target = (OBControl)findTarget(pt);
            if(target != null)
            {
                setStatus(STATUS_CHECKING);
                OBUtils.runOnOtherThread(new OBUtils.RunLambda()
                {
                    public void run() throws Exception
                    {
                        checkTarget(target,pt);
                    }
                });
            }
        }
    }

}
