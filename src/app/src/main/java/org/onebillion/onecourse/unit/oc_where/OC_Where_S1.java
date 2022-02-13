package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Where_S1 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();


    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(sortedFilteredControls("in.*"));
        objects.addAll(sortedFilteredControls("out.*"));
        objects.addAll(sortedFilteredControls("door.*"));

        setSceneXX(currentEvent());

    }

    @Override
    public void setSceneXX(String scene) {
        super.setSceneXX(scene);

        if (eventAttributes.get("target") != null) {
            target = objectDict.get(eventAttributes.get("target"));
        }


    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo1b);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_WAITING_FOR_DRAG),
                this);
    }

    private void demo1b() throws Exception {
        loadPointer(POINTER_LEFT);

        // point to the yellow jug
        playAudioScene("DEMO", 0, false);
        movePointerToPoint(
                OB_Maths.locationForRect(0.3f, 0.4f, this.bounds()),
                -67, 0.5f, true);
        waitAudio();
        playAudioScene("DEMO2", 0, true);

        // point to the bag
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.8f, this.bounds()),
                -67, 0.5f, true);
        playAudioScene("DEMO3", 0, true);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67, 0.5f, true);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }

}