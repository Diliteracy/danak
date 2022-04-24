package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBPath;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_S6 extends OC_Generic_Event {

    private List<OBControl> objects = new ArrayList<>();
    HashMap<String, List> containers;

    int maxFoods;
    int maxCapacity;

    public void setSceneXX(String scene) {
        for (OBControl obj : objects) {
            detachControl(obj);
            obj.hide();
        }
        super.setSceneXX(scene);

        objects.clear();
        objects.addAll(filterControls("object_.*"));
    }

    public void demo6a() throws Exception {
        setStatus(STATUS_BUSY);
        loadPointer(POINTER_LEFT);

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

        OBControl control = objectDict.get("object_2");
        OBControl place = objectDict.get("place_5");

        playAudioScene("DEMO2", 3, false);
        OC_Generic.pointer_moveToObject(control, -20, 0.3f, EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE), true, this);
        OC_Generic.pointer_moveToPointWithObject(control, place.getWorldPosition(), -15, 0.6f, true, this);
        playSfxAudio("place_object", false);
        waitForSecs(0.3f);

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

    public void setScene3a() {
        deleteControls("container_.*");
        loadEvent("master1");
        setSceneXX(currentEvent());
    }

    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                public void run() throws Exception {
                    checkDragAtPoint(pt);
                }
            });
        }
    }

    public void action_prepareScene(String scene, Boolean redraw) {
        maxFoods = Integer.parseInt(eventAttributes.get("food"));
        maxCapacity = maxFoods / 3;
        containers = new HashMap<>();

        for (OBControl container : filterControls("container.*"))
        {
            //
            containers.put((String) container.attributes().get("id"), new ArrayList<>(maxCapacity));
        }
        for (OBControl control : filterControls("object.*")) {
            control.setProperty("originalPosition", OC_Generic.copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
        //
        for (OBControl control : filterControls("place.*")) {
            control.hide();
        }
    }

    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);
            OBControl object = target;
            target = null;
            OBControl container = findContainer(pt);
            if (container != null) {
                if (action_isContainerAvailable(container)) {
                    action_placeObjectInContainer(object, container);
                    if (action_isPlacementOver()) {
                        waitSFX();
                        gotItRightBigTick(false);
                        waitSFX();
                        setReplayAudio((List<Object>) (Object) getAudioForScene(currentEvent(), "REPEAT2"));
                        playAudioQueuedScene("PROMPT2", 0.3f, false);
                    }
                } else {
                    action_wrongAnswer(object);
                    action_returnObject(object);
                }
            } else {
                action_returnObject(object);
            }
            setStatus(STATUS_AWAITING_CLICK);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public OBControl findContainer(PointF pt) {
        return finger(0, 2, filterControls("container.*"), pt);

    }

    public boolean action_isContainerAvailable(OBControl container) {
        List<OBControl> containersUsed = new ArrayList<>();
        for (OBControl control : filterControls("container.*"))
        {
            if (containers.get(control.attributes().get("id")).size() > 0)
            {
                containersUsed.add(control);
            }
        }
        //
        if (containersUsed.size() >= 3)
        {
            if (containersUsed.contains(container) && containers.get(container.attributes().get("id")).size() < maxCapacity)
            {
                return true;
            }
            else
            {
                return false;
            }
        }
        return true;
    }

    public void action_placeObjectInContainer(OBControl object, OBControl container) throws Exception {
        List<OBControl> placements = action_getPlacementsForContainer(container);
        float bestDistance = -1;
        OBControl bestPlacement = null;
        for (OBControl placement : placements) {
            if (placement.isEnabled()) {
                float distance = OB_Maths.PointDistance(placement.getWorldPosition(), object.getWorldPosition());
                if (bestDistance == -1 || distance < bestDistance) {
                    bestDistance = distance;
                    bestPlacement = placement;
                }
            }
        }
        if (bestPlacement != null) {
            object.disable();
            bestPlacement.disable();
            playSfxAudio("place_object", false);
            moveObjectToPoint(object, bestPlacement.getWorldPosition(), 0.3f, false);
            containers.get(container.attributes().get("id")).add(object);
        } else {
            action_returnObject(object);
        }

        setStatus(STATUS_AWAITING_CLICK);
    }

    public List<OBControl> action_getPlacementsForContainer(OBControl container) {
        List<OBControl> result = new ArrayList<>();
        for (OBControl place : filterControls("place.*")) {
            if (action_getOverlap(place, container) > 0) {
                result.add(place);
            }
        }
        return result;
    }

    public float action_getOverlap(OBControl first, OBControl second) {
        float width = Math.min(first.right(), second.right()) - Math.max(first.left(), second.left());
        if (width < 0) return 0;
        //
        float height = Math.min(first.bottom(), second.bottom()) - Math.max(first.top(), second.top());
        if (height < 0) return 0;
        //
        float overlap = (height * width) / (first.height() * first.width());
        //
        return overlap;
    }

    public void action_returnObject(OBControl object) throws Exception {
        PointF originalPosition = (PointF) object.propertyValue("originalPosition");
        moveObjectToPoint(object, originalPosition, 0.3f, false);
    }

    public boolean action_isPlacementOver() {
        List<OBControl> controls = filterControls("object.*");
        for (OBControl control : controls) {
            if (control.isEnabled()) return false;
        }
        return true;
    }

    public void action_wrongAnswer(OBControl target) throws Exception {
        gotItWrongWithSfx();
        playAudioQueuedScene("INCORRECT", 0.3f, false);
    }

    public void checkDragTarget(OBControl targ, PointF pt) {
        setStatus(STATUS_DRAGGING);
        target = targ;
        OC_Generic.sendObjectToTop(targ, this);
        targ.animationKey = (long) OC_Generic.currentTime();
        dragOffset = OB_Maths.DiffPoints(targ.position(), pt);
    }

    public OBControl findTarget(PointF pt) {
        return finger(0, 2, filterControls("object_.*"), pt, true);
    }

    public void touchDownAtPoint(final PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            if (action_isPlacementOver()) {
                final OBControl control = finger(0, 0, filterControls("button_food"), pt);
                if (control != null && control.isEnabled()) {
                    OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                        public void run() throws Exception {
                            action_touchYellowButton(control);
                        }
                    });
                }
            } else {
                final OBControl obj = findTarget(pt);
                if (obj != null) {
                    OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                        public void run() throws Exception {
                            checkDragTarget(obj, pt);
                        }
                    });
                }
            }
        }
    }

    public void action_touchYellowButton(OBControl obj) throws Exception {
        if (obj == objectDict.get("button_food")) {
            action_fin();

        } else {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            playAudioQueuedScene("INCORRECT2", 0.3f, false);
            setStatus(STATUS_AWAITING_CLICK);
        }
    }

    public void action_fin() {
        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
            public void run() throws Exception {
                gotItRightBigTick(true);
                waitForSecs(0.3f);
                //
                playAudioQueuedScene("CORRECT", 0.3f, true);
                waitForSecs(0.3f);
                //
                playAudioQueuedScene("FINAL", 0.3f, true);
                waitForSecs(0.3f);
                //
                if (performSel("finDemo", currentEvent())) {
                    waitForSecs(0.3f);
                }
                //
                nextScene();
            }
        });
    }
}
