package org.onebillion.onecourse.unit.oc_where;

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

/**
 * Created by Mohammad Hanifi
 */
public class OC_Where_S2j extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(filterControls("obj_.*"));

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
        OBUtils.runOnOtherThread(this::startScene);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK)
        {
            final OBControl control = finger(0, 0, filterControls("obj_.*"), pt);
            if (control != null && control.isEnabled())
            {
                OBUtils.runOnOtherThread(() -> checkTarget(control));
            }
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = target == control;

        // highlight touched object
        control.highlight();

        if (isAnswerCorrect) {
            control.disable();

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
}
