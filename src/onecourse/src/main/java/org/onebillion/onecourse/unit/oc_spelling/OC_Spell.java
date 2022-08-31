package org.onebillion.onecourse.unit.oc_spelling;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.keepchildreninschool.danak.core.persian_letter_handler.PersianEngineWrapper;
import org.onebillion.animation.OBAnim;
import org.onebillion.animation.OBAnimationGroup;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.media.OBImageManager;
import org.onebillion.model.OBFont;
import org.onebillion.onecourse.unit.oc_lettersandsounds.OC_Wordcontroller;
import org.onebillion.thread.OBConditionLock;
import org.onebillion.utils.OBUtils;
import org.onebillion.utils.OB_Maths;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBImage;
import org.onebillion.widget.OBLabel;
import org.onebillion.word.OBPhoneme;
import org.onebillion.word.OBWord;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by alan on 12/12/17.
 */

public class OC_Spell extends OC_Wordcontroller
{
    static final int OCSP_LETTER_AUDIO_NONE = 0,
            OCSP_LETTER_AUDIO_NAME = 1,
            OCSP_LETTER_AUDIO_SOUND = 2;
    Map<String,OBPhoneme> wordDict;
    List<String> words;
    float picScale;
    PointF picPosition,mainTextPosition;
    Boolean showPic,RADemo;
    int letterAudio;
    String currWordID;
    List<String>distractors;
    float textSize,dashWidth,dashSpace;
    List<OBLabel>labels,staticLabels;
    List<OBControl>dashes;
    OBFont font;
    OBControl hiSwatch,greySwatch;
    int letterIdx;
    List reminderAudio;
    Map<String,Map<String,String>> letterDict;
    OBConditionLock highlightLock;
    //shaheen mainlabel is a field now because we need it to show later
    OBLabel mainLabel;
    //end


    String normalText;

    //shaheen: we need this to have word phonemes
    protected List<OBPhoneme> wordPhonemes;
    //end
    public void miscSetUp()
    {
        wordDict = OBUtils.getInstance().LoadWordComponentsXML(true);
        String ws = parameters.get("words");
        words = Arrays.asList(ws.split(";"));
        currNo = 0;
        needDemo = OBUtils.getInstance().coalesce(parameters.get("demo"),"false").equals("true");
        showPic = OBUtils.getInstance().coalesce(parameters.get("showpic"),"true").equals("true");
        RADemo = OBUtils.getInstance().coalesce(parameters.get("rademo"),"false").equals("true");

        letterAudio = OCSP_LETTER_AUDIO_NAME;
        //shaheen: bcz we only want to pronounce alph_* letters
//        String laud = parameters.get("letteraudio");
//        if(laud != null)
//        {
//            if(laud.equals("none"))
//                letterAudio = OCSP_LETTER_AUDIO_NONE;
//            else if(laud.equals("lettersound"))
//                letterAudio = OCSP_LETTER_AUDIO_SOUND;
//        }
//end
        textSize = Float.parseFloat(OBUtils.getInstance().coalesce(eventAttributes.get("textsize"),"112"));
        font = OBUtils.getInstance().StandardReadingFontOfSize(textSize);

        if(showPic)
        {
            loadEvent("pic");
            OBControl pic = objectDict.get("pic");
            picScale = pic.scale();
            picPosition = pic.position();
            deleteControls("pic");
        }
        else
        {
            loadEvent("nopic");
        }
        OBControl tr = objectDict.get("textrect");
        mainTextPosition = new PointF(tr.position().x,tr.position().y);

        hiSwatch = objectDict.get("hiswatch");
        greySwatch = objectDict.get("greyswatch");
        hideControls(".*swatch");
        letterDict = LoadLetterXML(getLocalPath("letters.xml"));
    }

    public void setUpEvents()
    {
        events = new ArrayList<>();
        events.addAll(Arrays.asList("c,d,e".split(",")));
        int noscenes = words.size();
        while(events.size()  > noscenes)
            events.remove(events.size()-1);
        while(events.size()  < noscenes)
            events.add(events.get(events.size()-1));
        if(needDemo)
            events.add(0,"b");
        events.add(0,"a");
    }

    public void prepare()
    {
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        miscSetUp();
        setUpEvents();
        doVisual(currentEvent());
    }

    public long switchStatus(String  scene)
    {
        return setStatus(STATUS_WAITING_FOR_DRAG);
    }

    public void determineMixedUpPositionsForLabels(List<OBLabel>labs)
    {
        labs = OBUtils.getInstance().randomlySortedArray(labs);
        List<Map> comps = new ArrayList<>();
        Map ds = new HashMap();
        ds.put("fixed",false);
        ds.put("width",2.0f);
        comps.add(ds);
        Map spacer = null;
        for(OBLabel l : labs)
        {
            if(spacer != null)
                comps.add(spacer);
            Map d = new HashMap();
            d.put("fixed",true);
            d.put("width",l.width());
            d.put("obj",l);
            comps.add(d);
            spacer = new HashMap();
            spacer.put("fixed",false);
            spacer.put("width",1.0f);
        }
        ds = new HashMap();
        ds.put("fixed",false);
        ds.put("width",2.0f);
        comps.add(ds);
        RectF frme = objectDict.get("bottomrect") .frame();
        float totwidth = 0;
        float totvariable = 0;
        for(Map d : comps)
        {
            boolean fixed = (Boolean)(d.get("fixed"));
            if(fixed)
                totwidth += (Float)(d.get("width"));
            else
                totvariable += (Float)(d.get("width"));
        }
        float multiplier =(frme.width() - totwidth) / totvariable;
        float y = frme.top + frme.height() / 2;
        float x = 0;
        for(Map d : comps)
        {
            OBLabel l = (OBLabel) d.get("obj");
            if(l != null)
            {
                float tempx = x + l.width()  / 2;
                l.setProperty("botpos",new PointF(tempx, y));
                x += l.width();
            }
            else
            {
                x += (Float)(d.get("width")) * multiplier;
            }
        }
    }

    public List layOutDashesForLabels(List labs)
    {
        List ds = new ArrayList<>();
        int len = labs.size();
        float totalWidth = len * dashWidth +(len - 1) * dashSpace;
        float lft =(bounds().width() - totalWidth) / 2 + dashWidth / 2;
        float y = objectDict.get("textrect").bottom();
        int col = greySwatch.fillColor();
        for(int i = 0;i < len;i++)
        {
            OBControl c = new OBControl();
            c.setFrame(new RectF(0, 0, dashWidth, objectDict.get("dash").height() ));
            c.setPosition(lft, y);
            c.setZPosition(10);
            c.setBackgroundColor(col);
            c.hide();
            attachControl(c);
            ds.add(c);
            lft +=(dashWidth + dashSpace);
        }
        return ds;
    }


    public float rightMostLabelX()
    {
        float maxx = 0;
        for(OBLabel l : labels)
        {
            float r = l.right();
            if(r > maxx)
                maxx = r;
        }
        return maxx;
    }

    public void cleanScene()
    {
        //shaheen: because manilabel is just attached in a new version
        detachControl(mainLabel);
        //end
        detachControls(labels);
        detachControls(staticLabels);
        deleteControls("pic");
    }

    public void setUpImageWithName(String nm)
    {
        if (showPic)
        {
            OBImage im = OBImageManager.sharedImageManager().imageForName(nm);
            im.setScale(picScale);
            im.setPosition(picPosition);
            objectDict.put("pic",im);
            attachControl(im);
            im.hide();
        }
    }

    public void setSceneXX(String  scene)
    {
        cleanScene();
        reminderAudio = null;
        List<String>cwa = Arrays.asList(words.get(currNo).split(","));
        currWordID = cwa.get(0);
        distractors = cwa.subList(1,cwa.size());
        letterIdx = 0;
        OBWord orw = (OBWord) wordDict.get(currWordID);
        setUpImageWithName(orw.imageName);
        //shaheen: we need to have word phonemes
        wordPhonemes = orw.phonemes;
        //end

        //shaheen: we instantiate field member in a field style
        /*mainLabel = setUpMainLabel(orw.text);*/
        mainLabel = setUpMainLabel(orw.text);
        //end
        staticLabels = layOutString(orw.text,mainLabel);
        List<OBLabel>ls = new ArrayList<>();
        for(OBLabel l : staticLabels)
        {
            OBLabel lcopy = (OBLabel) l.copy();
            l.setColour(greySwatch.fillColor() );
            lcopy.setZPosition(l.zPosition()  + 20);
            lcopy.setProperty("origzpos",lcopy.zPosition());
            ls.add(lcopy);
            l.hide();
            lcopy.hide();
            attachControl(lcopy);
        }
        ls.addAll(distractorLabels(distractors));
        labels = ls;
        determineMixedUpPositionsForLabels(labels);
    }

    public OBLabel setUpMainLabel(String tx)
    {
        OBLabel mainLabel = new OBLabel(tx,font);
        mainLabel.setColour(Color.BLACK);
        RectF bb = boundingBoxForText(mainLabel.text(),font);
        float h = bb.height() + bb.top;
        float y = h / mainLabel.bounds().height();
        mainLabel.setAnchorPoint(0.5f, y);
        mainLabel.setPosition(mainTextPosition);
        //shaheen: we have to attach control
        attachControl(mainLabel);
        mainLabel.hide();
        //end
        return mainLabel;
    }

    List<OBLabel> distractorLabels(List<String>distrctors)
    {
        List labs = new ArrayList<>();
        for(String s : distrctors)
        {
            OBLabel l = new OBLabel(s,font);
            l.setColour(Color.BLACK);
            l.setZPosition(70);
            labs.add(l);
            l.setProperty("origzpos",l.zPosition());
            l.hide();
            attachControl(l);
        }
        return labs;
    }

    public int maxLetterLen()
    {
        int maxLen = 1;
        for(String s : letterDict.keySet() )
            if(s.length()  > maxLen)
                maxLen = s.length();
        return maxLen;
    }

    public int lengthOfNextLetterFromString(String text,int idx,int maxLen)
    {
        int endidx = idx + maxLen;
        if(endidx > text.length() )
            endidx = text.length();
        int len = endidx - idx;
        for(int j = len;j > 1;j--)
        {
            String tx = text.substring(idx,idx + j);
            if (letterDict.get(tx) != null)
                return j;
        }
        return 1;
    }

    //shaheen:check for initial letter fix
    String[] compoundLetters = new String[]{"او","خوا","ای","اُ","اِ","اَ"};
    //end

    // mohammad: most words with ein letter in wordcomponents.xml have phonemes.
    // but in this unit there is no need for these words' phonemes, so we will ignore them.
    protected List<String> ein = new ArrayList<>(Arrays.asList("ﻋَ","ﻌَ","ﻊَ","عَ","ﻋِ","ﻌِ","ﻊِ","عِ","ﻋُ","ﻌُ","ﻊُ","عُ","ﻋﺎ"));

    protected boolean doPhonemesHaveEin(List<OBPhoneme> phonemes) {
        for (OBPhoneme item : phonemes) {
            if (ein.contains(item.text)) {
                return true;
            }
        }
        return false;
    }
    // end

    List<String>arrayFromText(String text)
    {
        List<String>strarr = new ArrayList<>();
        //shaheen: if word phonemes isn't empty we have to work on that only
        if (!wordPhonemes.isEmpty() && !doPhonemesHaveEin(wordPhonemes)){
            int offset = 0;
            for (OBPhoneme item : wordPhonemes) {
                int length = item.text.length();
                String partToAdd = text.substring(offset, offset + length);
                char firstLetter = partToAdd.charAt(0);
                if (firstLetter == '\u200c' || firstLetter == ' ') {
                    offset++;
                    partToAdd = text.substring(offset, offset + length);
                }
                strarr.add(partToAdd);
                offset += length;
            }
            return strarr;
        }
        //end
        int maxlen = maxLetterLen();
        int i = 0;
        while(i < text.length() )
        {
            //shaheen:initial letter problem fix
            //            int l = lengthOfNextLetterFromString(text,i,maxlen);
            //            strarr.add(text.substring(i,i + l));
            //            i += l;
            if (i==0) {
                boolean isCompoundFound = false;
                for (String compoundLetter : compoundLetters)
                    if (normalText.startsWith(compoundLetter)) {
                        strarr.add(compoundLetter);
                        i += compoundLetter.length();
                        isCompoundFound=true;
                    }
                if (!isCompoundFound){
                    int l = lengthOfNextLetterFromString(text, i, maxlen);
                    strarr.add(text.substring(i, i + l));
                    i += l;
                }
            }else {
                int l = lengthOfNextLetterFromString(text, i, maxlen);
                strarr.add(text.substring(i, i + l));
                i += l;
            }
            //end
        }
        return strarr;
    }

    public List layOutString(String text,OBLabel mLabel)
    {
        //shaheen: we don't need to calculate lefts like this anymore

//        OBLabel label = new OBLabel(text,font);
//        List<Float>lefts = new ArrayList<>();
//        for(int i = 0;i < text.length();i++)
//        {
//            float f = label.textOffset(i);
//            lefts.add(f);
//        }
//        int i = 0;
        //end
        List<OBLabel> labs = new ArrayList<>();

        //  mohammad: this make direction of word rtl
        //  but word will starts from last letter.
        //
//        for(String s : arrayFromText(text))
        //shaheen: make use of library
        PersianEngineWrapper wrapper = new PersianEngineWrapper();
        normalText = text;
        text = wrapper.reshape(text,true);
        //end
        List<String> temp = arrayFromText(text);
        //shaheen: we need to remove half-space and space
        offset = 0;
        List<String> temp2 = new ArrayList<>();
        for(String phoneme: temp){
            if (!(phoneme.charAt(0) == '\u200c' || phoneme.charAt(0) == ' '))
                temp2.add(phoneme);
        }
        temp = temp2;
        //end
        Collections.reverse(temp);
            //shaheen: we need to use indexed loop now
//        for(String s : temp)
//        {
        for (int index = 0; index < temp.size(); index++) {
            String s = temp.get(index);
            //end
            OBLabel l = new OBLabel(s, font);
            l.setColour(Color.BLACK);
            l.setPosition(mLabel.position());
            //shaheen: we have to calculate a better left for rtl now
            //l.setLeft(mLabel.left() + lefts.get(i));
            l.setLeft(calculateLeft(index,mLabel, labs));
            //end
            l.setProperty("origpos",new PointF(l.position().x,l.position().y));
            l.setZPosition(50);
            l.setProperty("origzpos",l.zPosition());
            labs.add(l);
            attachControl(l);

            //shaheen
//            i+=s.length();
            //end
        }

        //  mohammad: this fix word starting letter
        Collections.reverse(labs);

        return labs;
    }

    /**
     * shaheen wrote this function
     * @param index where are we?
     * @param mainLabel a reference for left of zero ground list
     * @param addedLabels labels that are added until now
     * @return the amount of left a label should go
     */
    private float calculateLeft(int index, OBLabel mainLabel, List<OBLabel> addedLabels) {
        if (addedLabels.isEmpty())
            return mainLabel.left();
        OBLabel label = addedLabels.get(index - 1);
        return label.left() + (label.width()+5);
    }

    public void showPic() throws Exception
    {
        OBControl im = objectDict.get("pic");
        if(im != null  && im.hidden() )
        {
            im.show();
            playSfxAudio("picon",true);
        }
    }

    public void showWord() throws Exception
    {
        lockScreen();
        //shaheen: I commented these lines
        //we don't need to show the labels, we need to show main instead
//        for(OBLabel l : labels)
//        {
//            if(!l.hidden() )
//                return;
//            l.show();
//        }
        //shaheen: we have to set the top here
        mainLabel.setTop(labels.get(0).top());
        mainLabel.show();
        //end
        unlockScreen();
        playSfxAudio("wordon",true);
    }

    public void colourLabels(List<OBLabel>labs,int col)
    {
        lockScreen();
        for(OBLabel l : labs)
            l.setColour(col);
        unlockScreen();
    }

    public List<OBLabel> speakableLabels()
    {
        RectF botrect = objectDict.get("bottomrect") .frame();
        List ls = new ArrayList<>();
        for(OBLabel lab : labels)
        {
            if(!botrect.contains(lab.position().x, lab.position().y))
            {
                ls.add(lab);
            }
        }
        return ls;
    }
    public void speakWord(String wordId) throws Exception
    {
        List<OBLabel> ls = speakableLabels();
        colourLabels(ls,Color.RED);
        playAudioQueued(Arrays.asList((Object)wordId) ,true);
        waitForSecs(0.3f);
        colourLabels(ls,Color.BLACK);
    }
    public void showWordAndSpeak(String wordId) throws Exception
    {
        showWord();
        waitForSecs(0.3f);
        if(wordId != null)
        {
            speakWord(wordId);

            //shaheen
            offset = 0;
            //end
            //shaheen: after the word has been spoken we need to hide the label
            mainLabel.hide();
            for(OBLabel l : labels){
                if(!l.hidden() )
                    return;
                l.show();
            }
            //end
        }

    }

    public void flyWordToBottom() throws Exception
    {
        if(dashes == null)
        {
            lockScreen();
            for (OBLabel l : staticLabels)
                l.show();
            unlockScreen();
        }
        List anims = new ArrayList<>();
        for(OBLabel l : labels)
        {
            anims.add(OBAnim.moveAnim((PointF)l.propertyValue("botpos"),l));
            l.setProperty("staticLabelIndex",null);
        }
        playSfxAudio("panel",false);
        OBAnimationGroup.runAnims(anims,0.4,true,OBAnim.ANIM_EASE_IN_EASE_OUT,null);
        waitSFX();
        waitForSecs(0.2f);
    }

    public void blendWord()
    {
        List anims = new ArrayList<>();
        for(OBLabel lab : labels)
        {
            Integer n = null;
            if((n = (Integer)lab.propertyValue("staticLabelIndex"))!=null)
            {
                int i = n.intValue();
                OBLabel sl = staticLabels.get(i);
                anims.add(OBAnim.moveAnim((PointF) sl.propertyValue("origpos"),lab));
            }
        }
        OBAnimationGroup.runAnims(anims,0.3f,true,OBAnim.ANIM_EASE_IN_EASE_OUT,null);
        //shaheen: we have to hide blended labels because of how farsi works
        for (OBLabel item:labels)
            item.hide();
        //end
        //shaheen: mainlabel needs to be proper positioned
        mainLabel.setTop(labels.get(0).top());
        mainLabel.show();
        //end

    }
    public void highlightLetter(int idx) throws Exception
    {
        lockScreen();
        int i = 0;
        for(OBLabel l : staticLabels)
        {
            if(i == idx)
                l.setColour(hiSwatch.fillColor() );
            else
                l.setColour(greySwatch.fillColor() );
            i++;
        }
        unlockScreen();
        if(idx < staticLabels.size() )
            playSfxAudio("target",true);
    }

    public void highlightDash(int idx) throws Exception
    {
        lockScreen();
        int i = 0;
        for(OBControl c : dashes)
        {
            if(i == idx)
                c.setBackgroundColor(hiSwatch.fillColor() );
            else
                c.setBackgroundColor(greySwatch.fillColor() );
            i++;
        }
        unlockScreen();
        if(idx < staticLabels.size() )
            playSfxAudio("target",true);
    }

    List<OBLabel> candidateLabels()
    {
        RectF botrect = objectDict.get("bottomrect") .frame();
        List<OBLabel> ls = new ArrayList<>();
        for(OBLabel l : labels)
            if(botrect.contains(l.position().x, l.position().y))
                ls.add(l);
        return ls;
    }

    public OBLabel candidateLabelWithText(String text)
    {
        for(OBLabel l : candidateLabels() )
            if(l.text().equals(text) )
                return l;
        return null;
    }

    public void showDashes() throws Exception
    {
        lockScreen();
        for(OBControl c : dashes)
            c.show();
        unlockScreen();
        playSfxAudio("lineson",true);
    }

    public void showStuff() throws Exception
    {
        if(showPic)
        {
            showPic();
            waitForSecs(0.4f);
        }
        if(labels.get(0).hidden() )
        {
            showWordAndSpeak(currWordID);
            waitForSecs(0.4f);
            flyWordToBottom();
            highlightMarker();
        }
    }

    public void setUpReplay()
    {
        setReplayAudioScene(currentEvent(), "PROMPT.REPEAT");
    }

    public void doMainXX() throws Exception
    {
        showStuff();
        setUpReplay();
        playAudioQueuedScene("PROMPT",false);
    }

    public void hideAll() throws Exception
    {
        playSfxAudio("alloff",false);
        lockScreen();
        hideControls("pic");
        for(OBLabel lab : labels)
            lab.hide();
        unlockScreen();
        waitForSecs(0.1f);
        waitSFX();
    }

    public void nextScene()
    {
        if(++eventIndex >= events.size() )
            OBUtils.runOnOtherThread(new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    fin();
                }
            });
        else
        {
            try
            {
                waitForSecs(0.3f);
                if(status()  != STATUS_DOING_DEMO)
                {
                    hideAll();
                    waitForSecs(0.2f);
                }
                OBUtils.runOnOtherThread(new OBUtils.RunLambda()
                {
                    public void run() throws Exception
                    {
                        setScene(events.get(eventIndex));
                    }
                });
            }
            catch(Exception e)
            {

            }
        }
    }

    public void flashCurrLetter()
    {
        OBLabel l = staticLabels.get(letterIdx);
        try
        {
            for(int i = 0;i < 3;i++)
            {
                l.setColour(greySwatch.fillColor() );
                waitForSecs(0.2f);
                l.setColour(hiSwatch.fillColor() );
                waitForSecs(0.2f);
            }
        }
        catch(Exception exception)
        {
        }
        l.setColour(hiSwatch.fillColor() );
    }
    public void considerReprompt(final long sttime)
    {
        try
        {
            if(reminderAudio != null)
            {
                waitForSecs(0.3f);
                waitAudio();
                if(sttime == statusTime)
                    reprompt(sttime,reminderAudio,4, new OBUtils.RunLambda()
                    {
                        public void run () throws Exception
                        {
                            if (sttime == statusTime)
                            {
                                flashCurrLetter();
                                reminderAudio = null;
                            }
                        }
                    });
            }
        }
        catch(Exception e)
        {
        }
    }

    public void reprompt (final long sttime, final List<Object> audio, float delaySecs, final OBUtils.RunLambda actionBlock)
    {
        if (statusChanged(sttime))
            return;
        OBUtils.runOnOtherThreadDelayed(delaySecs, new OBUtils.RunLambda()
        {
            public void run() throws Exception
            {
                if(!statusChanged(sttime))
                {
                    if(audio != null)
                    {
                        boolean wait = (actionBlock != null);
                        playAudioQueued(audio, wait);
                    }
                    if (actionBlock != null)
                        actionBlock.run();
                }
            }
        });
    }

    public void endBody()
    {
        considerReprompt(statusTime);
    }

    public void highlightMarker() throws Exception
    {
        highlightLetter(letterIdx);
    }

    public void buttonDemo() throws Exception
    {
        PointF butPt = OB_Maths.locationForRect(0.5f,1.1f, OBMainViewController.getInstance().topRightButton.frame);
        PointF offpt = new PointF();
        offpt.set(butPt);
        offpt.y = (boundsf().height() + 1);

        loadPointerStartPoint(offpt,butPt);
        theMoveSpeed = bounds().width();
        moveObjects(Arrays.asList(thePointer),butPt,-1,OBAnim.ANIM_EASE_IN_EASE_OUT);
        waitForSecs(0.01f);
        playAudioQueuedScene("DEMO3",true);
        waitForSecs(0.4f);
        thePointer.hide();
    }

    public void nextLetter(OBLabel currLabel) throws Exception
    {
        if(++letterIdx >= staticLabels.size() )
        {
            waitForSecs(0.2f);
            waitAudio();
            currLabel.setColour(Color.BLACK);
            waitForSecs(0.2f);
            //shaheen: we need to highlight mainlabel only and staticlabels one by one
            hideLabelsAndShowMainLabel();
//            blendWord();
//            speakWord(currWordID);
            //end
            gotItRightBigTick(true);
            currNo++;
            waitForSecs(0.4f);
            nextScene();
        }
        else
        {
            final OBConditionLock lck = highlightLock = new OBConditionLock(PROCESS_NOT_DONE);
            OBUtils.runOnOtherThread(new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    lck.lockWhenCondition(PROCESS_DONE);
                    lck.unlock();
                    waitForSecs(0.2f);
                    highlightMarker();
                }
            });
            switchStatus(currentEvent());
            long sttime = statusTime;
            waitForSecs(0.2f);
            waitAudio();
            lck.lock();
            lck.unlockWithCondition(PROCESS_DONE);
            currLabel.setColour(Color.BLACK);
            considerReprompt(sttime);
        }
    }

    /**
     * shaheen wrote this function
     * we need to hide static labels and show main label only
     */
    private void hideLabelsAndShowMainLabel() throws Exception {
        mainLabel.setTop(staticLabels.get(0).top());
        for (int i = 0; i < staticLabels.size(); i++) {
             staticLabels.get(i).hide();
             labels.get(i).hide();
        }
        mainLabel.show();
        waitForSecs(0.2f);
        mainLabel.setColour(Color.RED);
        playAudioQueued(Arrays.asList(currWordID) ,true);
        mainLabel.setColour(Color.BLACK);
        waitForSecs(0.8f);
        mainLabel.hide();
    }

    public void hideCurrentMarker()
    {
        staticLabels.get(letterIdx).hide();
    }

    public void playLetterAudio(String tx)
    {
        if(letterAudio == OCSP_LETTER_AUDIO_SOUND)
            playLetterSound(tx);
        else if(letterAudio == OCSP_LETTER_AUDIO_NAME)
            playLetterName(tx);
    }
    //shaheen:added for initial letter problem fix
    int offset = 0;
    //end
    public void checkDragAtPoint(PointF pt)
    {
        try
        {
            setStatus(STATUS_CHECKING);
            OBLabel lab =(OBLabel)target;
            target = null;
            OBLabel currStaticLabel = staticLabels.get(letterIdx);
            RectF tframe = new RectF(currStaticLabel .frame());
            if(dashes != null)
                tframe.union(dashes.get(letterIdx).frame());
            if(!lab .frame().intersect(tframe))
            {
                moveObjects(Arrays.asList((OBControl)lab),(PointF)lab.propertyValue("botpos"),-1,OBAnim.ANIM_EASE_IN_EASE_OUT);
                lab.setZPosition((Float)lab.propertyValue("origzpos"));
                switchStatus(currentEvent());
                return;
            }
            if(lab.text().equals(currStaticLabel.text() ) )
            {
                moveObjects(Arrays.asList((OBControl)lab),currStaticLabel.position(),-1,OBAnim.ANIM_EASE_IN_EASE_OUT);
                lab.setProperty("staticLabelIndex",letterIdx);
                playSfxAudio("letterin",false);
                lab.setZPosition((Float)lab.propertyValue("origzpos"));
                hideCurrentMarker();
                waitForSecs(0.1f);
                waitSFX();
                if(letterAudio != OCSP_LETTER_AUDIO_NONE)
                {
                    lab.setColour(Color.RED);
                    //shaheen
//                    playLetterAudio(lab.text() );
                    if (!wordPhonemes.isEmpty() && !doPhonemesHaveEin(wordPhonemes)){
                        playLetterAudio(wordPhonemes.get(letterIdx).text);
                    } else {
                        char c = normalText.charAt(letterIdx + offset);
                        if (c == '\u200c' || c == ' ') {
                            offset++;
                            c = normalText.charAt(letterIdx + offset);
                        }
                        String soundToPlay = String.valueOf(c);
                        if (letterIdx==0) {
                            for (String compoundLetter : compoundLetters)
                                if (normalText.startsWith(compoundLetter)) {
                                    soundToPlay = compoundLetter;
                                    offset = compoundLetter.length() - 1;
                                }
                        }
                        playLetterAudio(String.valueOf(soundToPlay));
                    }
                    //end
                }
                nextLetter(lab);
                return;
            }
            gotItWrongWithSfx();
            moveObjects(Arrays.asList((OBControl)lab),(PointF)lab.propertyValue("botpos"),-2,OBAnim.ANIM_EASE_IN_EASE_OUT);
            lab.setZPosition((Float)lab.propertyValue("origzpos"));
            switchStatus(currentEvent());
        }
        catch(Exception exception)
        {
        }
    }

    public void touchMovedToPoint(PointF pt,View v)
    {
        if(status()  == STATUS_DRAGGING)
            target.setPosition(OB_Maths.AddPoints(pt, dragOffset));
    }


    public void touchUpAtPoint(final PointF pt,View v)
    {
        if(status()  == STATUS_DRAGGING)
        {
            OBUtils.runOnOtherThread(new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    checkDragAtPoint(pt);
                }
            });
        }
    }

    public void checkDragTargetPoint(PointF pt)
    {
        setStatus(STATUS_DRAGGING);
        if(highlightLock != null)
        {
            highlightLock.lock();
            highlightLock.unlockWithCondition(PROCESS_DONE);
        }
        target.setZPosition(target.zPosition()  + 30);
        dragOffset = OB_Maths.DiffPoints(target.position(), pt);
    }

    public Object findTarget(PointF pt)
    {
        if(objectDict.get("bottomrect").frame().contains(pt.x,pt.y))
            for(OBLabel l : labels)
            {
                if(l.frame().contains(pt.x, pt.y))
                    return l;
            }
        return null;
    }

    public void touchDownAtPoint(final PointF pt,View v)
    {
        if(status()  == STATUS_WAITING_FOR_DRAG)
        {
            target = (OBControl)findTarget(pt);
            if(target != null)
            {
                setStatus(STATUS_CHECKING);
                OBUtils.runOnOtherThread(new OBUtils.RunLambda()
                {
                    public void run() throws Exception
                    {
                        checkDragTargetPoint(pt);
                    }
                });
            }
        }
    }

}
