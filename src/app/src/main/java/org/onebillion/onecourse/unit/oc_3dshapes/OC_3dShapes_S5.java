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
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */

public class OC_3dShapes_S5 extends OC_SectionController {
    private final List<OBControl> objects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private int correctAnswersCount = 0;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        targets = new ArrayList<>();
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::startScene);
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
        }

        targets.clear();
        targets.addAll(filterControls("obja.*"));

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

                waitForSecs(0.3f);

                demo();
                if (!currentEvent().equals("5l")) {
                    animateShapesOut();
                }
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

    public void startScene() throws Exception {
        animateShapesIn();
        OBMisc.doSceneAudio(4, currentEvent(), setStatus(STATUS_AWAITING_CLICK), this);
    }

    private void animateShapesIn() throws Exception {
        List<OBAnim> anims = new ArrayList<>();
        for (OBControl obj : objects) {
            obj.enable();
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
            anims.add(OBAnim.propertyAnim(propertyName, propertyValue, obj));
            if (obj.attributes().get("rotation") != null)
                anims.add(OBAnim.rotationAnim((float) Math.toRadians(
                        Float.valueOf((String) obj.attributes().get("rotation"))), obj));
            if (obj.attributes().get("scale") != null)
                anims.add(OBAnim.scaleAnim(
                        Float.valueOf((String) obj.attributes().get("scale")), obj));
        }
        playSfxAudio("slide-on", false);
        OBAnimationGroup.runAnims(anims, 0.7, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitSFX();
    }

    private void animateShapesOut() throws Exception {
        List<OBAnim> anims = new ArrayList<>();
        for (OBControl obj : objects) {
            obj.enable();
            String propertyName = obj.attributes().get("initialpos").toString();
            float propertyValue = 0f;
            switch (propertyName) {
                case "left":
                    propertyValue = obj.left() - this.bounds().width();
                    break;
                case "top":
                    propertyValue = obj.top() - this.bounds().height();
                    break;
                case "right":
                    propertyValue = obj.right() + this.bounds().width();
                    break;
                case "bottom":
                    propertyValue = obj.bottom() + this.bounds().height();
                    break;
            }
            anims.add(OBAnim.propertyAnim(propertyName, propertyValue, obj));
            if (obj.attributes().get("rotation") != null)
                anims.add(OBAnim.rotationAnim((float) Math.toRadians(
                        Float.valueOf((String) obj.attributes().get("rotation"))), obj));
            if (obj.attributes().get("scale") != null)
                anims.add(OBAnim.scaleAnim(
                        Float.valueOf((String) obj.attributes().get("scale")), obj));
        }
        playSfxAudio("slide-off", false);
        OBAnimationGroup.runAnims(anims, 0.7, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitSFX();
    }

    private void demo() throws Exception {
        switch (currentEvent()) {
            case "5a":
            case "5c":
            case "5f":
            case "5g":
                demoPointToOneObject();
                break;
            case "5b":
            case "5d":
            case "5e":
                demoPointToTwoObjects();
                break;
            case "5j":
                demo5j();
                break;
            case "5l":
                demo5l();
                break;
        }
    }

    private void demoPointToOneObject() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("CORRECT", 0, false);
        OC_Generic.pointer_moveToObjectByName(
                "obja0",
                -16,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16,0.6f,true);
        thePointer.hide();
    }

    private void demoPointToTwoObjects() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("CORRECT", 0, false);
        OC_Generic.pointer_moveToObjectByName(
                "obja0",
                -16,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("CORRECT", 1, false);
        OC_Generic.pointer_moveToObjectByName(
                "obja1",
                -16,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16,0.6f,true);
        thePointer.hide();
    }

    private void demo5j() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("CORRECT", 0, false);
        OC_Generic.pointer_moveToObjectByName(
                "obja0",
                -16,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_TOP),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("CORRECT", 1, false);
        OC_Generic.pointer_moveToObjectByName(
                "obja1",
                -16,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_TOP),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16,0.6f,true);
        thePointer.hide();
    }

    private void demo5l() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("CORRECT", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(0.9f, 0.85f, this.bounds()),
                -16,0.6f,true);
        waitAudio();
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obja0",
                -16,
                0.8f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        OC_Generic.pointer_moveToObjectByName(
                "obja1",
                -16,
                0.8f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );

        OC_Generic.pointer_moveToObjectByName(
                "obja2",
                -16,
                0.8f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16,0.6f,true);
        thePointer.hide();
    }
}
