package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import com.google.common.collect.Iterables;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Sharing_S5 extends OC_SectionController {
    private OBControl button;
    private final List<OBControl> numbers = new ArrayList<>();

    private String correctAnswer;
    private boolean shouldObjectsReturn;
    private int currentContainer = 1;

    private OBControl counter;
    private OBControl draggingObject;
    private final List<OBControl> groupsStartingObjects = new ArrayList<>();
    private final List<OBControl> objects = new ArrayList<>();

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        button = objectDict.get("button");

        for (OBControl con : filterControls("number_.*")) {
            con.hide();
            OBControl numberLabel = new OBLabel(con.attributes().get("number").toString(),
                    OBUtils.standardTypeFace(), applyGraphicScale(70));
            numberLabel.setPosition(con.position());
            numberLabel.hide();
            attachControl(numberLabel);
            numbers.add(numberLabel);
        }

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : Iterables.concat(objects, groupsStartingObjects)) {
            con.hide();
            detachControl(con);
        }
        objects.clear();
        hideNumbers();
        groupsStartingObjects.clear();
        for (OBControl con : filterControls("container_.*")) {
            objectDict.remove(con.attributes().get("id"));
        }
        super.setSceneXX(scene);

        correctAnswer = eventAttributes.get("correct_answer");
        shouldObjectsReturn = Boolean.valueOf(eventAttributes.get("return_objects"));

        OBControl counterBox = objectDict.get("counter");
        counterBox.hide();
        counter = new OBLabel(counterBox.attributes().get("number").toString(),
                OBUtils.standardTypeFace(), applyGraphicScale(70));
        counter.setPosition(counterBox.position());
        attachControl(counter);
        counter.show();
        objects.add(counter);

         for (OBControl con : filterControls("container_[2-9]")) {
             con.hide();
         }
         objects.addAll(filterControls("container_.*"));

         disableButton();

        for (OBControl con : filterControls("group_.*")) {
            groupsStartingObjects.add(con.copy());
            objects.add(con);
        }

        currentContainer = 1;
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo5a);
    }

    @Override
    public void doMainXX() throws Exception {
        playSceneAudio("", STATUS_WAITING_FOR_DRAG);
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if(status() == STATUS_DRAGGING) {
            draggingObject.setPosition(OB_Maths.AddPoints(pt, dragOffset));
            counter.hide();
        }
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            draggingObject = finger(0, 0, filterControls("group_.*"), pt, true);
            if (draggingObject != null) {
                setStatus(STATUS_DRAGGING);
                draggingObject.setZPosition(13);
                draggingObject.highlight();
                dragOffset = OB_Maths.DiffPoints(draggingObject.position(), pt);
            }
        } else if (status() == STATUS_WAITING_FOR_BUTTON_CLICK) {
            OBControl control = finger(0, 0, Collections.singletonList(button), pt);
            if (control != null) {
                OBUtils.runOnOtherThread(() -> {
                    try {
                        button.highlight();
                        waitForSecs(0.2);
                        stopAllAudio();
                        playSfxAudio("add_box", false);
                        button.lowlight();
                        disableButton();

                        objectDict.get(String.format("container_%s", currentContainer)).show();
                        playSceneAudio("_FEEDBACK2", STATUS_WAITING_FOR_DRAG);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        } else if (status() == STATUS_AWAITING_CLICK) {
            OBLabel label = (OBLabel) finger(0, 0, numbers, pt);
            if (label != null) {
                OBUtils.runOnOtherThread(() -> {
                    setStatus(STATUS_BUSY);

                    if (label.text().equals(correctAnswer)) {
                        label.setColourOverlay(Color.RED);
                        gotItRightBigTick(true);
                        playAudioQueuedScene("CORRECT", 0.3f, true);
                        if (shouldObjectsReturn) {
                            hideNumbers();
                            moveObjectsToStartingPoint();
                        }
                        waitForSecs(0.5f);
                        label.setColourOverlay(Color.BLACK);
                        nextScene();
                    } else {
                        gotItWrongWithSfx();
                        waitSFX();
                        setStatus(STATUS_AWAITING_CLICK);
                        playAudioQueuedScene("INCORRECT", 0.3f, false);
                    }
                });
            }
        }
    }

    @Override
    public void touchUpAtPoint(final PointF pt,View v) {
        if(status() == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(() -> checkDragAtPoint(pt));
        }
    }

    @Override
    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);

            if (RectF.intersects(
                    objectDict.get(String.format("container_%s", currentContainer)).frame(),
                    draggingObject.frame())
            ) {
                placeGroupInContainer();
                draggingObject.disable();
                draggingObject = null;
                currentContainer += 1;

                if (objectDict.get(String.format("container_%s", currentContainer)) != null) {
                    button.lowlight();
                    enableButton();
                    switch (currentContainer) {
                        case 2:
                            playSceneAudio("_FEEDBACK", STATUS_WAITING_FOR_BUTTON_CLICK);
                            break;
                        case 3:
                            playSceneAudio("_FEEDBACK3", STATUS_WAITING_FOR_BUTTON_CLICK);
                            break;
                        default:
                            setStatus(STATUS_WAITING_FOR_BUTTON_CLICK);
                    }
                } else {
                    for (OBControl con : numbers) {
                        con.show();
                    }
                    playSceneAudio("2", STATUS_AWAITING_CLICK);
                }
                return;
            }

            returnGroupToStartingPosition();
            draggingObject = null;
            setStatus(STATUS_WAITING_FOR_DRAG);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playSceneAudio(String promptPostfix, int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                promptPostfix,
                this);
    }

    private void demo5a() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        OC_Generic.pointer_moveToObjectByName(
                "group_2",
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_RIGHT),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, false);
        OC_Generic.pointer_moveToObjectByName(
                "container_1",
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_RIGHT, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "group_2",
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        objectDict.get("group_2").highlight();
        playAudioScene("DEMO", 2, false);
        OC_Generic.pointer_moveToPointWithObject(
                objectDict.get("group_2"),
                objectDict.get("container_1").position(),
                -10,
                0.6f,
                true,
                this
        );
        waitAudio();
        playSfxAudio("place_object", false);
        objectDict.get("group_2").lowlight();
        waitSFX();
        enableButton();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 3, false);
        OC_Generic.pointer_moveToObjectByName(
                "container_1",
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_RIGHT, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 4, false);
        OC_Generic.pointer_moveToObject(
                button,
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        waitAudio();

        OC_Generic.pointer_moveToObject(
                button,
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();
        button.highlight();
        playSfxAudio("add_box", true);
        objectDict.get("container_2").show();
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObject(
                button,
                -10,
                0.6f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        button.lowlight();
        disableButton();
        objectDict.get("container_2").hide();

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67,0.5f,true);

        thePointer.hide();

        moveObjectsToStartingPoint();

        nextScene();
    }

    private void moveObjectsToStartingPoint() throws Exception {
        playSfxAudio("return_objects", false);
        List<OBAnim> anims = new ArrayList<>();
        for (OBControl con : filterControls("group_.*")) {
            PointF delta = OB_Maths.DiffPoints(getStartingObjectPosition(con), con.position());
            anims.add(OBAnim.moveAnim(OB_Maths.AddPoints(con.position(), delta), con));
        }
        OBAnimationGroup.runAnims(anims, 0.5f, true,
                OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitSFX();
    }

    private PointF getStartingObjectPosition(OBControl obj) {
        for (OBControl startingObject : groupsStartingObjects) {
            if (startingObject.attributes().get("id").equals(obj.attributes().get("id"))) {
                return startingObject.position();
            }
        }
        return null;
    }

    private void placeGroupInContainer() throws Exception {
        PointF destination = objectDict.get(
                String.format("container_%s", currentContainer)).position();
        moveObjects(
                Collections.singletonList(draggingObject),
                destination,
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );

        playSfxAudio("place_object", true);
        draggingObject.lowlight();
    }

    private void returnGroupToStartingPosition() {
        moveObjects(
                Collections.singletonList(draggingObject),
                getStartingObjectPosition(draggingObject),
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );

        draggingObject.lowlight();
    }

    private void disableButton() {
        button.disable();
        button.setHighlightColour(Color.argb(180, 127, 127, 127));
    }

    private void enableButton() {
        button.enable();
        button.setHighlightColour(Color.argb(255, 255, 255, 255));
    }

    private void hideNumbers() {
        for (OBControl con : numbers) {
            con.hide();
        }
    }
}
