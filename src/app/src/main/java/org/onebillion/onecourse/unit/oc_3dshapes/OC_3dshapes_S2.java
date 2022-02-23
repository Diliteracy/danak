package org.onebillion.onecourse.unit.oc_3dshapes;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OC_3dshapes_S2 extends OC_SectionController {

    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();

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
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();
        objects.addAll(filterControls("obj.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }

        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6a);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl control = finger(0, 0, filterControls("obj.*"), pt);
            if (control != null && control.isEnabled()) {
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

            control.disable();

            gotItRightBigTick(true);
            waitForSecs(0.3f);

            waitForSecs(0.3f);

            lockScreen();

            for (OBControl obj : objects) {
                obj.lowlight();
                obj.enable();
                obj.setOpacity(1);
            }

            unlockScreen();

            waitForSecs(0.3f);
            nextScene();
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

    private void demo6a() throws Exception {

        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(
                0.38f,
                0.5f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, true);

        waitForSecs(0.3f);

        playAudioScene("DEMO", 2, true);

        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }
}
