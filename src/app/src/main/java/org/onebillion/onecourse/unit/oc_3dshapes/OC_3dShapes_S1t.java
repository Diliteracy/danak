package org.onebillion.onecourse.unit.oc_3dshapes;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */

public class OC_3dShapes_S1t extends OC_SectionController {
    private final List<OBControl> objects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private int correctAnswersCount = 0;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        targets = new ArrayList<>();
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo1t);
    }

    @Override
    public void setSceneXX(String scene) {
        objectDict.clear();
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();
        objects.addAll(filterControls("obj.*"));

        for (OBControl obj : objects) {
            try {
                String propertyName = obj.attributes().get("initialpos").toString();
                switch (propertyName) {
                    case "left":
                        obj.setLeft(obj.left() - this.bounds().width());
                        break;
                    case "top":
                        obj.setTop(obj.top() - this.bounds().height());
                        break;
                    case "right":
                        obj.setRight(obj.right() + this.bounds().width());
                        break;
                    case "bottom":
                        obj.setBottom(obj.bottom() + this.bounds().height());
                        break;
                }
            } catch (NullPointerException ignore) {
                obj.hide();
            }
        }

        targets.clear();
        targets.addAll(filterControls("obj.*y"));

        correctAnswersCount = 0;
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

    public void demo1t() throws Exception {
        playAudioScene("DEMO", 0, true);
        for (int i = 1 ; i < 6 ; i++) {
            playAudioScene("DEMO", i, true);
            animateShapeIn(filterControls(String.format("obj%s.*", i)).get(0));
        }
        startScene();
    }

    public void demo1u() throws Exception {
        playAudioScene("DEMO", 0, true);
        for (int i = 1 ; i < 6 ; i++) {
            playAudioScene("DEMO", i, true);
            animateShapeIn(filterControls(String.format("obj%s.*", i)).get(0));
        }
        startScene();
    }

    public void demo1v() throws Exception {
        playAudioScene("DEMO", 0, true);
        for (int i = 1 ; i < 6 ; i++) {
            playAudioScene("DEMO", i, true);
            animateShapeIn(filterControls(String.format("obj%s.*", i)).get(0));
        }
        startScene();
    }

    public void demo1w() throws Exception {
        playAudioScene("DEMO", 0, true);
        for (int i = 1 ; i < 7 ; i++) {
            playAudioScene("DEMO", i, true);
            animateShapeIn(filterControls(String.format("obj%s.*", i)).get(0));
        }
        playAudioScene("DEMO", 7, true);
        nextScene();
    }

    public void demo1x() throws Exception {
        playAudioScene("DEMO", 0, true);
        for (int i = 1 ; i < 6 ; i++) {
            playAudioScene("DEMO", i, true);
            animateShapeIn(filterControls(String.format("obj%s.*", i)).get(0));
        }
        playAudioScene("DEMO", 6, true);
        nextScene();
    }

    public void startScene() throws Exception {
        OBMisc.doSceneAudio(4, currentEvent(), setStatus(STATUS_AWAITING_CLICK), this);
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
                gotItRightBigTick(false);
                waitSFX();
                waitForSecs(0.15f);
                gotItRightBigTick(true);
                waitForSecs(0.3f);
                playAudioQueuedScene("FINAL", 0.3f, true);
                waitForSecs(0.3f);

                lockScreen();

                for (OBControl obj : objects) {
                    obj.lowlight();
                    obj.enable();
                    obj.setOpacity(1);
                }

                unlockScreen();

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

    private void animateShapeIn(OBControl obj) throws Exception {
        obj.enable();

        if (obj.attributes().get("is2d") != null && obj.attributes().get("is2d").toString().equals("true")) {
            playSfxAudio("popon", false);
            obj.show();
            waitSFX();
            return;
        }

        String propertyName = obj.attributes().get("initialpos").toString();
        float propertyValue = 0f;
        switch (propertyName) {
            case "left":
                propertyValue = obj.left() + this.bounds().width();
                break;
            case "top":
                propertyValue = obj.top() + this.bounds().height();
                break;
            case "right":
                propertyValue = obj.right() - this.bounds().width();
                break;
            case "bottom":
                propertyValue = obj.bottom() - this.bounds().height();
                break;
        }
        List<OBAnim> anims = new ArrayList<>();
        anims.add(OBAnim.propertyAnim(propertyName, propertyValue, obj));

        playSfxAudio("slide", false);
        OBAnimationGroup.runAnims(anims, 0.7, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitSFX();
    }
}
