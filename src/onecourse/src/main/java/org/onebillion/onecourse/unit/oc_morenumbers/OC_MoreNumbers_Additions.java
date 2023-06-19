package org.onebillion.onecourse.unit.oc_morenumbers;

import android.graphics.PointF;
import android.graphics.Typeface;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.onecourse.OC_SectionController;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBLabel;

import java.util.Arrays;

/**
 * Created by michal on 06/04/2017.
 */

public class OC_MoreNumbers_Additions
{
    public static void insertIntoGroup(OBGroup group, int num, float size, int colour, PointF position, OC_SectionController sectionController)
    {
        Typeface typeface = AssetUtils.INSTANCE.getStandardTypeFace();
        OBLabel label = new OBLabel(String.format("%s",num),typeface,size);
        label.setColour(colour);
        label.setScale(1.0f/group.scale());
        OBGroup numGroup = new OBGroup(Arrays.asList((OBControl)label));
        numGroup.sizeToTightBoundingBox();
        sectionController.attachControl(numGroup);
        numGroup.setPosition(position);
        group.insertMember(numGroup,0,"number");
        group.objectDict.put("label",label);
        numGroup.setZPosition(10);
    }

    public static void buttonSet(int state, OC_SectionController sectionController)
    {
        OBGroup button = (OBGroup)sectionController.objectDict.get("button_arrow");
        sectionController.lockScreen();
        button.objectDict.get("selected").hide();
        button.objectDict.get("inactive").hide();
        if(state == 1)
            button.objectDict.get("selected").show();
        else if(state == 2)
            button.objectDict.get("inactive").show();
        sectionController.unlockScreen();
    }

}
