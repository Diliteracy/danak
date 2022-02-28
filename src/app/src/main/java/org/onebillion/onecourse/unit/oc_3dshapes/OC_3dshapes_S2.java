package org.onebillion.onecourse.unit.oc_3dshapes;

import static org.onebillion.onecourse.widget.OBPresenter.BouncesForWalk;
import static org.onebillion.onecourse.widget.OBPresenter.PathForWalk;

import android.graphics.Path;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OBSectionController;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.mainui.model.ConfigManager;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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

        if (scene.equals("2a")) {
            objectDict.get("orangegirl").hide();
            objectDict.get("yellowboy").hide();
            objectDict.get("orangegirlwalk").hide();
            objectDict.get("yellowboywalk").hide();
        }

        super.setSceneXX(scene);

    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo2a);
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

    private void demo2a() throws Exception {

        loadPointer(POINTER_LEFT);

        movePointerToPoint(OB_Maths.locationForRect(
                0.55f,
                0.66f,
                this.bounds()), -35, 0.5f, true);
        playAudioScene("DEMO", 0, true);
        waitForSecs(0.3f);

        OBGroup child1 = (OBGroup) objectDict.get("orangegirlwalk");
        OBGroup child2 = (OBGroup) objectDict.get("yellowboywalk");
        walkChildIn(child1);
        walkChildIn(child2);
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);

        playAudioScene("DEMO", 2, true);
        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.3);
        nextScene();
    }

    public void walkChildIn(final OBGroup child) {
        hideAllSublayers(child);
        child.objectDict.get("skinstop").hide();

        PointF loc = new PointF(0f, 449.3178f);
        child.show();

        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.moveAnim(loc, child), OBAnim.sequenceAnim(child, OBUtils.getFramesList("walk", 1, 8), 0.1f, true)), 2, false, OBAnim.ANIM_LINEAR,
                new OBUtils.RunLambda() {
                    @Override
                    public void run() throws Exception {
                        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                            public void run() throws Exception {
                                lockScreen();
                                hideSublayers(child, "walk");
                                objectDict.get("orangegirl").show();
                                objectDict.get("yellowboy").show();
                                unlockScreen();
                            }
                        });
                    }
                },
                this);

    }

    public void hideAllSublayers(OBGroup child) {
        for (String key : child.objectDict.keySet()) {
            child.objectDict.get(key).hide();
        }
    }

    public void hideSublayers(OBGroup child, String layerName) {
        for (String key : child.objectDict.keySet()) {
            if (key.startsWith(layerName))
                child.objectDict.get(key).hide();
        }
    }

}
