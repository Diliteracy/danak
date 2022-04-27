package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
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
    int currentLeftNumber = 0, currentMiddleNumber = 0, currentRightNumber = 0;
    public List<String> numbers;
    private boolean actionFinished = false;
    private String currentScene;

    List<OBControl> options = new ArrayList<>();

    private OC_Dragon leftDragon, middleDragon, rightDragon;
    private PointF leftDragonOriginPosition, middleDragonOriginPosition, rightDragonOriginPosition;

    public void setSceneXX(String scene) {
        for (OBControl obj : objects) {
            detachControl(obj);
            obj.hide();
        }
        super.setSceneXX(scene);

        currentScene = scene;
        objects.clear();
        objects.addAll(filterControls("object_.*"));

        options.clear();
    }

    public void setScene6a() {
        loadEvent("6a");

        leftDragon = new OC_Dragon(
                (OBGroup) objectDict.get("dragon_1"),
                (OBGroup) objectDict.get("walking_dragon_1"),
                this);
        middleDragon = new OC_Dragon(
                (OBGroup) objectDict.get("dragon_2"),
                (OBGroup) objectDict.get("walking_dragon_2"),
                this);
        rightDragon = new OC_Dragon(
                (OBGroup) objectDict.get("dragon_3"),
                (OBGroup) objectDict.get("walking_dragon_3"),
                this);

        leftDragonOriginPosition = leftDragon.getWalkingDragon().copy().position();
        middleDragonOriginPosition = middleDragon.getWalkingDragon().copy().position();
        rightDragonOriginPosition = rightDragon.getWalkingDragon().copy().position();

        leftDragon.getWalkingDragon().setLeft(
                leftDragon.getWalkingDragon().left() + this.bounds().width());
        middleDragon.getWalkingDragon().setLeft(
                middleDragon.getWalkingDragon().left() + this.bounds().width());
        rightDragon.getWalkingDragon().setLeft(
                rightDragon.getWalkingDragon().left() + this.bounds().width());
    }

    public void demo6a() throws Exception {
        setStatus(STATUS_BUSY);
        loadPointer(POINTER_LEFT);

        leftDragon.walk(leftDragonOriginPosition, 2f, false);
        middleDragon.walk(middleDragonOriginPosition, 2f, false);
        rightDragon.walk(rightDragonOriginPosition, 2f, true);

        //first point
        movePointerToPoint(OB_Maths.locationForRect(
                0.63f,
                0.57f,
                this.bounds()), -55, 0.5f, false);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 0, true); //lookthreeveryhungrydragons
        waitAudio();
        waitForSecs(0.3f);

//        for (Map.Entry<String, OBControl> o : obGroup1.objectDict.entrySet()) {
//            if (o.getKey().contains("smoke_red"))
//                options.add(o.getValue());
//        }
//        for (Map.Entry<String, OBControl> o : obGroup2.objectDict.entrySet()) {
//            if (o.getKey().contains("smoke_red"))
//                options.add(o.getValue());
//        }
//        for (Map.Entry<String, OBControl> o : obGroup3.objectDict.entrySet()) {
//            if (o.getKey().contains("smoke_red"))
//                options.add(o.getValue());
//        }
//        for (OBControl con : options) {
//            attachControl(con);
//            con.show();
//        }

        playSfxAudio("dragon_open", true);

        for (OBControl con : options) {
            detachControl(con);
            con.hide();
        }
        //point to the red button
        movePointerToPoint(OB_Maths.locationForRect(
                0.10f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 1, true); //thisredbuttonbringsfood
        waitAudio();
        waitForSecs(0.3f);

        //point to the score
        movePointerToPoint(OB_Maths.locationForRect(
                0.90f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 2, true); //yougetascoreforsharingthefoodfairly
        waitAudio();
        waitForSecs(0.3f);

        //point to the red button to start
        movePointerToPoint(OB_Maths.locationForRect(
                0.10f,
                0.87f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();
        waitForSecs(0.3f);

        playAudioScene("DEMO", 3, true); //touchtheredbuttontostart
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.3);

        setStatus(STATUS_AWAITING_CLICK);
        actionFinished = true;
    }

    public void demo6b() throws Exception {
        loadPointer(POINTER_LEFT);

        for (OBControl obj : objects) {
            attachControl(obj);
            obj.show();
        }

        playSfxAudio("food_cabbage", true);
        playAudioScene("DEMO2", 0, true); //cabbages
        waitAudio();
        waitForSecs(0.3f);

        //point to cabbages
        movePointerToPoint(OB_Maths.locationForRect(
                0.63f,
                0.45f,
                this.bounds()), -55, 0.5f, true);

        playAudioScene("DEMO2", 1, true); //butthisdragonhasthemall
        waitAudio();
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(
                0.63f,
                0.68f,
                this.bounds()), -55, 0.5f, true);

        playAudioScene("DEMO2", 2, true); //dragcabbagestosharethemfairly
        waitAudio();
        waitForSecs(0.3f);

        OBControl control = objectDict.get("object_2");
        OBControl place = objectDict.get("place_5");

        playAudioScene("DEMO2", 3, false); //likethis
        OC_Generic.pointer_moveToObject(control, -20, 0.3f, EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE), true, this);
        OC_Generic.pointer_moveToPointWithObject(control, place.getWorldPosition(), -15, 0.6f, true, this);
        playSfxAudio("place_object", false);
        action_returnObject(control);
        waitForSecs(0.3f);

        //point to the yellow button
        movePointerToPoint(OB_Maths.locationForRect(
                0.55f,
                0.88f,
                this.bounds()), -55, 0.5f, true);
        waitAudio();

        playAudioScene("DEMO2", 4, true); //whenyouhavefinishedtouchthisbutton
        waitAudio();
        waitForSecs(0.3f);

        thePointer.hide();
        waitForSecs(0.7f);

        setStatus(STATUS_DRAGGING);
    }

    public void demo6c() throws Exception {
        playSfxAudio("food_carrot", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6d() throws Exception {
        playSfxAudio("food_turnip", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6e() throws Exception {
        playSfxAudio("food_cucumber", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6f() throws Exception {
        playSfxAudio("food_potato", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6g() throws Exception {
        playSfxAudio("food_onion", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6h() throws Exception {
        playSfxAudio("food_orange", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6i() throws Exception {
        playSfxAudio("food_cake", true);

        startScene(STATUS_DRAGGING);
    }

    public void demo6j() throws Exception {
        playSfxAudio("food_cake", true);

        startScene(STATUS_DRAGGING);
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
        if (eventAttributes.get("food") != null) {
            numbers = Arrays.asList(eventAttributes.get("food").split(","));
            currentLeftNumber = Integer.parseInt(numbers.get(0));
            currentMiddleNumber = Integer.parseInt(numbers.get(1));
            currentRightNumber = Integer.parseInt(numbers.get(2));

            maxFoods = currentLeftNumber + currentMiddleNumber + currentRightNumber;
            maxCapacity = maxFoods / 3;
        }

        containers = new HashMap<>();

        for (OBControl container : filterControls("container.*")) {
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
            if (actionFinished)
                setStatus(STATUS_AWAITING_CLICK);
            else setStatus(STATUS_DRAGGING);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public OBControl findContainer(PointF pt) {
        return finger(0, 2, filterControls("container.*"), pt);

    }

    public boolean action_isContainerAvailable(OBControl container) {
        List<OBControl> containersUsed = new ArrayList<>();
        for (OBControl control : filterControls("container.*")) {
            if (containers.get(control.attributes().get("id")).size() > 0) {
                containersUsed.add(control);
            }
        }
        //
        if (containersUsed.size() >= 3) {
            if (containersUsed.contains(container) && containers.get(container.attributes().get("id")).size() < maxCapacity) {
                return true;
            } else {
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

            String c = String.valueOf(container.attributes().get("id"));
            String p = String.valueOf(object.attributes().get("parent"));
            if (c.contains("left"))
                currentLeftNumber++;
            else if (c.contains("middle"))
                currentMiddleNumber++;
            else if (c.contains("right"))
                currentRightNumber++;

            if (p.contains("left"))
                currentLeftNumber--;
            else if (p.contains("middle"))
                currentMiddleNumber--;
            else if (p.contains("right"))
                currentRightNumber--;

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
        if (containers.size() == 0)
            return false;
        else
            return currentLeftNumber == currentRightNumber && currentLeftNumber == currentMiddleNumber;
    }

    public boolean action_isFeedingFinished() {
        if (actionFinished)
            return true;
        else
            return false;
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
        OBControl control1, control2;
        if (status() == STATUS_AWAITING_CLICK) {
            if (action_isPlacementOver() && !action_isFeedingFinished()) {
                control1 = finger(0, 0, filterControls("button_food"), pt);
                if (control1 != null && control1.isEnabled()) {
                    OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                        public void run() throws Exception {
                            action_touchYellowButton(control1);
                        }
                    });
                }
            } else if (action_isFeedingFinished()) {
                control2 = finger(0, 0, filterControls("red_button"), pt);
                if (control2 != null && control2.isEnabled()) {
                    OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
                        public void run() throws Exception {
                            action_touchRedButton(control2);
                        }
                    });
                }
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
                playAudioQueuedScene("REPEAT2", 0.3f, false);

                setStatus(STATUS_AWAITING_CLICK);

                actionFinished = true;
            }
        });
    }

    public void action_touchRedButton(OBControl obj) throws Exception {
        if (obj == objectDict.get("red_button")) {
            playSfxAudio("button_open", true);
            actionFinished = false;
            waitForSecs(0.3f);
            nextScene();

        } else {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            playAudioQueuedScene("INCORRECT2", 0.3f, false);
            setStatus(STATUS_AWAITING_CLICK);
        }
    }

    private void startScene(int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                this);
    }
}
