package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.oc_compare.OC_Compare_S4m;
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
        objects.addAll(filterControls("obj.*"));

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
            if (currentScene.equals("1b")) {
                final OBControl control = finger(0, 0, filterControls("obj_door.*"), pt);
                if (control != null && control.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> checkTarget(control));
                }
            } else {
                final OBControl control = finger(0, 0, filterControls("obj.*"), pt);
                if (control != null && control.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> checkTarget(control));
                }
            }


        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        OBControl closeDoor = objectDict.get("obj_doorclosed");
        OBControl halfOpenDoor = objectDict.get("obj_doorhalfopen");
        OBControl openDoor = objectDict.get("obj_dooropen");

        boolean isAnswerCorrect = targets.contains(control);

        if (currentScene.equals("1b")) {
            if (isAnswerCorrect) {

                OBAnim anim = new OBAnimBlock() {
                    @Override
                    public void runAnimBlock(float frac) {
                        if (frac == 0f) {
                            attachControl(closeDoor);
                            closeDoor.show();
                            detachControl(halfOpenDoor);
                            halfOpenDoor.hide();
                            detachControl(openDoor);
                            openDoor.hide();
                        }
                        else if (frac == 0.5f) {
                            detachControl(closeDoor);
                            closeDoor.hide();
                            attachControl(halfOpenDoor);
                            halfOpenDoor.show();
                            attachControl(openDoor);
                            openDoor.show();
                        }
                        else if (frac ==1f) {
                            detachControl(closeDoor);
                            closeDoor.hide();
                            detachControl(halfOpenDoor);
                            halfOpenDoor.hide();
                            attachControl(openDoor);
                            openDoor.show();
                        }

                    }
                };
                OBAnimationGroup.runAnims(Collections.singletonList(anim), 1f, true,
                        OBAnim.ANIM_EASE_IN_EASE_OUT, this);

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
            goToCard(OC_Where_S1l.class, (String) params, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}