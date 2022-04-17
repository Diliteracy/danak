package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_S6 extends OC_Generic_Event {

    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> placeHolders = new ArrayList<>();
    private List<OBControl> startObjects = new ArrayList<>();
    private OBControl draggingObject;

    HashMap<String, List> containers;


    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl obj : objects) {
            detachControl(obj);
            obj.hide();
        }

        for (OBControl con : placeHolders) {
            detachControl(con);
            con.hide();
        }

        super.setSceneXX(scene);

        objects.clear();
        placeHolders.clear();
        objects.addAll(filterControls("object_.*"));
        placeHolders.addAll(filterControls("placeholder_.*"));
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6a);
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

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            draggingObject = finger(0, 0, filterControls("object_.*"), pt);
            if (draggingObject != null) {
                OBUtils.runOnOtherThread(() -> {
                    setStatus(STATUS_DRAGGING);
                    draggingObject.setZPosition(13);
                    dragOffset = OB_Maths.DiffPoints(draggingObject.position(), pt);
                });
            }
        }
    }

    private PointF getStartingObjectPosition() {
        for (OBControl obj : startObjects) {
            if (obj.attributes().get("id").equals(draggingObject.attributes().get("id"))) {
                return obj.position();
            }
        }
        return null;
    }


    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(() -> checkDragAtPoint(pt));
        }
    }

    @Override
    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);

            wrongAnswer();
            draggingObject = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void correctAnswer() throws Exception {
        OBControl placeHolder = OBMisc.nearestControlToPoint(placeHolders,
                draggingObject.position());
        placeHolders.remove(placeHolder);
        PointF destination = placeHolder.position();
        moveObjects(
                Collections.singletonList(draggingObject),
                destination,
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );

        gotItRightBigTick(true);
        waitForSecs(0.3f);
        nextScene();
    }

    private void wrongAnswer() throws Exception {
        moveObjects(
                Collections.singletonList(draggingObject),
                getStartingObjectPosition(),
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );

        gotItWrongWithSfx();
        waitSFX();
        setStatus(STATUS_WAITING_FOR_DRAG);
        playAudioQueuedScene("INCORRECT", 0.3f, false);
    }

    private void demo6a() throws Exception {
        loadPointer(POINTER_LEFT);

        //first point
        movePointerToPoint(OB_Maths.locationForRect(
                0.65f,
                0.75f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();

        playAudioScene("DEMO", 0, true);
        waitAudio();
        waitForSecs(0.3f);

        //point to the red button
        movePointerToPoint(OB_Maths.locationForRect(
                0.10f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, true);
        waitAudio();
        waitForSecs(0.3f);


        //point to the score
        movePointerToPoint(OB_Maths.locationForRect(
                0.90f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 2, true);
        waitAudio();
        waitForSecs(0.3f);

        //point to the red button to start
        movePointerToPoint(OB_Maths.locationForRect(
                0.10f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 3, true);
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.3);

        for (OBControl obj : objects) {
            attachControl(obj);
            obj.show();
        }

        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO2", 0, true);
        waitAudio();
        waitForSecs(0.3f);

        //point to cabbages
        movePointerToPoint(OB_Maths.locationForRect(
                0.63f,
                0.45f,
                this.bounds()), -55, 0.5f, true);

        playAudioScene("DEMO2", 1, true);
        waitAudio();
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(
                0.63f,
                0.68f,
                this.bounds()), -55, 0.5f, true);

        playAudioScene("DEMO2", 2, true);
        waitAudio();
        waitForSecs(0.3f);

      /*  OBControl control = objectDict.get("object_2");
        OBGroup container = (OBGroup) objectDict.get("container_right");

        playAudioScene("DEMO2", 3, false);
        OC_Generic.pointer_moveToObject(control, -20, 0.3f, EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE), true, this);
        waitForSecs(0.1f);

        OC_Generic.pointer_moveToPointWithObject(control, OB_Maths.worldLocationForControl(0.3f, 0.5f, container), -25, 0.6f, true, this);
        action_placeObjectInContainer(control, container);
        waitAudio();
        waitForSecs(0.3f);*/

        //point to the yellow button
        movePointerToPoint(OB_Maths.locationForRect(
                0.55f,
                0.88f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();

        playAudioScene("DEMO2", 4, true);
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.7f);
        //
        nextScene();
    }

    public void action_placeObjectInContainer(OBControl object, OBGroup container) throws Exception {
        playSfxAudio("place_object", false);
        //
        lockScreen();
        object.disable();
        object.hide();
        unlockScreen();
        //
        containers.get(container.attributes().get("id")).add(object);

        action_returnObject(object);


    }

    public void action_returnObject(OBControl object) throws Exception {
        PointF originalPosition = (PointF) object.propertyValue("originalPosition");
        moveObjectToPoint(object, originalPosition, 0.3f, false);
    }

}
