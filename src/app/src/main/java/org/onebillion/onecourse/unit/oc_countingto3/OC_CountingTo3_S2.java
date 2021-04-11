package org.onebillion.onecourse.unit.oc_countingto3;

import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.unit.generic.OC_Generic_ColourObjects;

/**
 * Created by pedroloureiro on 17/01/2017.
 */

public class OC_CountingTo3_S2 extends OC_Generic_ColourObjects
{
    public OC_CountingTo3_S2()
    {
        super();
    }


    public String value_paintPotPrefix()
    {
        return "paintpot";
    }

    public String value_objectPrefix()
    {
        return "obj";
    }

    public Boolean value_canReplaceColours()
    {
        return false;
    }

    public Boolean value_mustPickCorrectColour()
    {
        return true;
    }

    public void demo2a() throws Exception
    {
        setStatus(STATUS_DOING_DEMO);
        loadPointer(POINTER_MIDDLE);
        //
        action_playNextDemoSentence(false); // Now let’s colour some stars. Like this.
        OBGroup paintpot = (OBGroup)objectDict.get("paintpot_1");
        movePointerToPoint(paintpot.position(), -10, 1.2f, true);
        waitAudio();
        //
        action_playSelectPaintpotSoundEffect(false);
        action_selectPaintPoint(paintpot);
        //
        OBControl object = objectDict.get("obj_3");
        movePointerToPoint(object.position(), -10, 0.6f, true);
        action_playColourObjectSoundEffect(false);
        action_colourObjectWithSelectedColour(object);
        waitForSecs(0.3);
        //
        thePointer.hide();
        waitForSecs(0.7);
        //
        nextScene();
    }



}
