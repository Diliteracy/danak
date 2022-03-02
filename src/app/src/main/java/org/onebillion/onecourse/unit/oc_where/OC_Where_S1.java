package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.oc_compare.OC_Compare_S4m;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Where_S1 extends OC_SectionController {
    private List<OBControl> outObjects = new ArrayList<>();
    private List<OBControl> inObjects = new ArrayList<>();
    private List<OBControl> others = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private String currentScene;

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
        super.setSceneXX(scene);

        currentScene = scene;
        inObjects.addAll(filterControls("obj_in.*"));
        outObjects.addAll(filterControls("obj_out.*"));
        others.addAll(filterControls("obj_door.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String targetNames = eventAttributes.get("target");
            targets.add(objectDict.get(targetNames));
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

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl control = finger(0, 0, filterControls("obj_.*"), pt);
            if (control != null && control.isEnabled()) {
                OBUtils.runOnOtherThread(() -> checkTarget(control));
            }
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = targets.contains(control);

        if (currentScene.equals("1b")) {
            if (isAnswerCorrect) {
                OBControl cupboardback = objectDict.get("obj_doorclosed");
                detachControl(cupboardback);
                cupboardback.hide();

                nextScene();
            }
        } else {
            control.highlight();

            if (isAnswerCorrect) {

                control.disable();

                gotItRightBigTick(true);
                waitForSecs(0.3f);

                waitForSecs(0.3f);

                lockScreen();

                for (OBControl obj : inObjects) {
                    obj.lowlight();
                    obj.enable();
                    obj.setOpacity(1);
                }

                for (OBControl obj : outObjects) {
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
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }

    private void demo1b() throws Exception {
        demoButtons();
        waitForSecs(0.3f);
        nextScene();

        playAudioScene("DEMO", 0, false);

        //point to the closed door
        movePointerToPoint(OB_Maths.locationForRect(
                0.38f, 0.45f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();

        startScene();

    }

    public void demo1b3() throws Exception {
        playAudioScene("DEMO", 0, true);
        nextScene();
    }

    public void demo1c() throws Exception {
        loadPointer(POINTER_LEFT);
        playAudioScene("DEMO", 0, true);
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, false);
        //point to the bat
        movePointerToPoint(OB_Maths.locationForRect(
                0.33f, 0.34f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 2, false);
        //point to the drum
        movePointerToPoint(OB_Maths.locationForRect(
                0.87f, 0.73f,
                this.bounds()), -10, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();
        nextScene();

    }

    @Override
    public void fin() {
        try {
            waitForSecs(0.3f);
            goToCard(OC_Where_S1l.class, (String) params,false);
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

}