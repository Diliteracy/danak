package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;
import android.view.View;


import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;

import java.util.Arrays;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_Quiz extends OC_Quiz {

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
    }

    public void setSceneQ1() {
        loadEvent("Q1");
        for (OBControl place : filterControls("place.*")) {
            detachControl(place);
            place.hide();
        }
        action_createNumbers();
    }

    public void setSceneQ2() {
        loadEvent("Q2");
    }

    public void setSceneQ3() {
        loadEvent("Q3");
    }

    public void setSceneQ4() {
        loadEvent("Q4");
    }

    public void setSceneQ5() {
        loadEvent("Q5");
    }

    public void setSceneQ6() {
        loadEvent("Q6");
    }

    public void setSceneQ7() {
        loadEvent("Q7");
    }

    public void setSceneQ8() {
        loadEvent("Q8");
    }

    public void setSceneQ9() {
        loadEvent("Q9");
    }

    public void setSceneQ10() {
        loadEvent("Q10");
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        super.touchDownAtPoint(pt, v);
        if (status() == STATUS_AWAITING_CLICK) {
            switch (currentEvent()) {
                case "Q1":
                case "Q2":
                case "Q3":
                case "Q4":
                case "Q5":
                case "Q6":
                case "Q7":
                case "Q8":
                case "Q9":
                case "Q10":
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {

    }

    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
    }

    public void action_createNumbers() {
        OC_Generic_Event oc_generic_event = new OC_Generic_Event();
        for (OBControl number : filterControls("number.*")) {
            oc_generic_event.action_createLabelForControl(number, 1.2f);
            number.show();
        }
    }

}
