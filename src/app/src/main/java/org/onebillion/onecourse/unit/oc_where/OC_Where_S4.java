package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.view.View;

import com.google.common.collect.Iterables;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Where_S4 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private List<OBControl> otherObjects = new ArrayList<>();
    private int correctAnswersCount = 0;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : Iterables.concat(objects, otherObjects)) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();
        objects.addAll(filterControls("kid_.*"));

        otherObjects.clear();
        otherObjects.addAll(filterControls("obj_.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }
        correctAnswersCount = 0;
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo4a);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK)
        {
            final OBControl control = finger(0, 0, filterControls("kid_.*"), pt);
            if (control != null && control.isEnabled())
            {
                OBUtils.runOnOtherThread(() -> checkTarget(control));
            }
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = targets.contains(control);

        // highlight touched object
        control.highlight();

        if (isAnswerCorrect) {
            correctAnswersCount++;
            control.disable();

            // all targets touched
            if (correctAnswersCount == targets.size()) {
                gotItRightBigTick(true);
                waitForSecs(0.3f);
                playAudioQueuedScene("FINAL", 0.3f, true);
                waitForSecs(0.3f);

                lockScreen();

                for (OBControl obj : objects)
                {
                    obj.lowlight();
                    obj.enable();
                    obj.setOpacity(1);
                }

                unlockScreen();

                waitForSecs(0.3f);
                nextScene();
            } else {
                gotItRightBigTick(false);
                setStatus(STATUS_AWAITING_CLICK);
            }
        } else {
            gotItWrongWithSfx();
            waitSFX();
            control.lowlight();
            setStatus(STATUS_AWAITING_CLICK);
            playAudioQueuedScene("INCORRECT", 0.3f, false);
        }
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }

    private void demo4a() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO",0,false);
        movePointerToPoint(
                OB_Maths.locationForRect(0.70f, 0.58f, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO2",0,false);
        movePointerToPoint(OB_Maths.locationForRect(0.45f, 0.66f, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO3",0,false);
        movePointerToPoint(OB_Maths.locationForRect(0.76f, 0.40f, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        waitForSecs(0.5f);

        movePointerToPoint(
                OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67,0.5f,true);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }
}
