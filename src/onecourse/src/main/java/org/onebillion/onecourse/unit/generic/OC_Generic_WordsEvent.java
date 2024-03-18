package org.onebillion.onecourse.unit.generic;

import android.graphics.Color;
import android.graphics.Typeface;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBLabel;
import org.onebillion.word.OBPhoneme;

import java.util.Map;

/**
 * OC_Generic_WordsEvent
 * Generic Event for Literacy Activities. Contains a collection of functions to highlight text
 *
 * Created by pedroloureiro on 28/06/16.
 */
public class OC_Generic_WordsEvent extends OC_Generic_Event
{
    public Map<String,OBPhoneme> wordComponents;
    public Boolean needDemo;
    public float textSize;


    public OC_Generic_WordsEvent()
    {
        super();
    }


    public void miscSetup()
    {
        wordComponents = OBUtils.LoadWordComponentsXML(true);
    }


    @Override
    public void setSceneXX (String scene)
    {
        super.setSceneXX(scene);
    }


    public void action_setColourForLabel (OBLabel label, int colour)
    {
        label.setColour(colour);
    }


    public void action_highlightLabel (OBLabel label, Boolean high)
    {
        lockScreen();
        if (high) action_setColourForLabel(label, Color.RED);
        else action_setColourForLabel(label, Color.BLACK);
        unlockScreen();
    }


    public OBLabel action_setupLabel (String text)
    {
        Typeface tf = AssetUtils.INSTANCE.getStandardTypeFace();
        // mohammad: adding some random character while creating the label
        // and then change the label's text to what it should be
        // will fix cuts at the start or end of some words
        OBLabel label = new OBLabel("." + text + ".", tf, applyGraphicScale(textSize));
        label.setString(text);
        label.setColour(Color.BLACK);
        label.setZPosition(OC_Generic.getNextZPosition(this));
        label.texturise(false, this);
        //
        label.hide();
        label.disable();
        attachControl(label);
        return label;
    }
}
