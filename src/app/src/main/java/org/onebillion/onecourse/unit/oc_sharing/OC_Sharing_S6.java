package org.onebillion.onecourse.unit.oc_sharing;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.SessionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.generic.OC_Generic_Event;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by zahra hosseini
 */
public class OC_Sharing_S6 extends OC_Generic_Event {

    private final List<OBControl> objects = new ArrayList<>();
    private final List<PointF> objectsOriginalPosition = new ArrayList<>();
    private final HashMap<String, List<OBControl>> containers = new HashMap<>();
    private int currentLeftNumber, currentMiddleNumber, currentRightNumber;
    private List<String> numbers;
    private boolean actionFinished = false;
    private OBLabel label;
    private OBControl score;
    private int scoreNum = 0, increment = 0;

    private OC_Dragon leftDragon, middleDragon, rightDragon;
    private PointF leftDragonOriginPosition, middleDragonOriginPosition, rightDragonOriginPosition;

    public void setSceneXX(String scene) {
        for (OBControl obj : objects) {
            detachControl(obj);
            obj.hide();
        }
        super.setSceneXX(scene);

        objects.clear();
        objects.addAll(filterControls("object_.*"));
        objectsOriginalPosition.clear();
        Random rand = new Random();
        for (OBControl obj : objects) {
            objectsOriginalPosition.add(obj.copy().position());
            obj.setTop(obj.bottom() - this.bounds().height());
            int bounceDirection = rand.nextInt(3);
            switch (bounceDirection) {
                case 0:
                    // bounce left
                    obj.setLeft(obj.left() + 20f);
                    break;
                case 1:
                    // bounce in place. do nothing
                    break;
                case 2:
                    // bounce right
                    obj.setLeft(obj.left() - 20f);
                    break;
            }
        }
        int maxNum = Math.max(currentLeftNumber, currentMiddleNumber);
        maxNum = Math.max(maxNum, currentRightNumber);

        if (!scene.equals("6j")) {
            if (maxNum == currentLeftNumber) {
                leftDragon.setExpression(OC_Dragon.Expression.SMUG);
                leftDragon.animateYellowSmoke(0.5f, false);
            } else {
                leftDragon.setExpression(OC_Dragon.Expression.ENVIOUS_RIGHT);
                leftDragon.animateRedSmoke(0.5f, false);
            }

            if (maxNum == currentMiddleNumber) {
                middleDragon.setExpression(OC_Dragon.Expression.SMUG);
                middleDragon.animateYellowSmoke(0.5f, false);
            } else {
                if (maxNum == currentRightNumber)
                    middleDragon.setExpression(OC_Dragon.Expression.ENVIOUS_RIGHT);
                else if (maxNum == currentLeftNumber)
                    middleDragon.setExpression(OC_Dragon.Expression.ENVIOUS_LEFT);

                middleDragon.animateRedSmoke(0.5f, false);
            }

            if (maxNum == currentRightNumber) {
                rightDragon.setExpression(OC_Dragon.Expression.SMUG);
                rightDragon.animateYellowSmoke(0.5f, false);
            } else {
                rightDragon.setExpression(OC_Dragon.Expression.ENVIOUS_LEFT);
                rightDragon.animateRedSmoke(0.5f, false);
            }
        }

        for (OBControl place : filterControls("place.*")) {
            if (place.attributes().get("disable").equals("true")) {
                place.disable();
            }
        }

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

        score = objectDict.get("score");
        label = action_createLabelForControl(score);
        label.sizeToBoundingBox();
        label.setPosition(score.position());
        label.setColour(Color.RED);
        label.setString(String.valueOf(scoreNum));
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

        playSfxAudio("dragon_open", false);
        leftDragon.animateRedSmoke(0.5f, false);
        middleDragon.animateRedSmoke(0.5f, false);
        rightDragon.animateRedSmoke(0.5f, true);
        waitSFX();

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
                0.94f,
                0.90f,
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

        setStatus(STATUS_WAITING_FOR_DRAG);
        actionFinished = true;
    }

    public void demo6b() throws Exception {
        setStatus(STATUS_BUSY);
        loadPointer(POINTER_LEFT);

        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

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

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6c() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6d() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6e() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6f() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6g() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6h() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6i() throws Exception {
        setStatus(STATUS_BUSY);
        animateDropFoodsOnContainers();
        playSfxAudio(eventAttributes.get("sound"), true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6j() throws Exception {
        setStatus(STATUS_BUSY);
        playSfxAudio("food_gone", true);

        leftDragon.setExpression(OC_Dragon.Expression.ANGRY);
        middleDragon.setExpression(OC_Dragon.Expression.ANGRY);
        rightDragon.setExpression(OC_Dragon.Expression.ANGRY);

        leftDragon.animateRedSmoke(0.5f, false);
        middleDragon.animateRedSmoke(0.5f, false);
        rightDragon.animateRedSmoke(0.5f, false);


        playAudioScene("DEMO", 0, true);
        playAudioScene("DEMO", 1, true);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        waitSFX();

        leftDragon.showMouthOpen();
        middleDragon.showMouthOpen();
        rightDragon.showMouthOpen();

        waitSFX();

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);

        leftDragon.animateRedSmoke(0.5f, false);
        middleDragon.animateRedSmoke(0.5f, false);
        rightDragon.animateRedSmoke(0.5f, false);

        playSfxAudio("dragon_open", false);

        waitForSecs(2f);

        PointF endPosition = OB_Maths.locationForRect(
                -0.2f,
                0.65f,
                this.bounds());

        leftDragon.walkOut(endPosition, 2f, false);
        middleDragon.walkOut(endPosition, 2f, false);
        rightDragon.walkOut(endPosition, 2f, true);

        leftDragon.getDragon().hide();
        middleDragon.getDragon().hide();
        rightDragon.getDragon().hide();

        playAudioScene("DEMO", 2, true);
        playAudioScene("DEMO", 3, true);

        SessionController.getInstance().unitCompleted(this);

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
        }

        if (eventAttributes.get("increment") != null)
            increment = Integer.parseInt(eventAttributes.get("increment"));

        for (OBControl container : filterControls("container.*")) {
            containers.put((String) container.attributes().get("id"), new ArrayList<>());
            for (OBControl obj : filterControls("object.*")) {
                if (obj.attributes().get("parent").equals((String) container.attributes().get("id")))
                    containers.get((String) container.attributes().get("id")).add(obj);
            }
        }
        for (OBControl control : filterControls("object.*")) {
            control.setProperty("originalPosition", OC_Generic.copyPoint(control.position()));
            control.setProperty("originalScale", control.scale());
        }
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
                action_placeObjectInContainer(object, container);
            } else {
                action_returnObject(object);
                setStatus(STATUS_WAITING_FOR_DRAG);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public OBControl findContainer(PointF pt) {
        return finger(0, 2, filterControls("container.*"), pt);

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
            bestPlacement.disable();

            for (OBControl obj : filterControls("place.*")) {
                if (obj.attributes().get("id").equals(object.attributes().get("placement")))
                    obj.enable();
            }

            object.attributes().put("placement", bestPlacement.attributes().get("id"));

            String id = String.valueOf(container.attributes().get("id"));
            String parent = String.valueOf(object.attributes().get("parent"));
            if (id.contains("left") && !parent.contains("left")) {
                object.attributes().put("parent", "container_left");
                currentLeftNumber++;
            } else if (id.contains("middle") && !parent.contains("middle")) {
                object.attributes().put("parent", "container_middle");
                currentMiddleNumber++;
            } else if (id.contains("right") && !parent.contains("right")) {
                object.attributes().put("parent", "container_right");
                currentRightNumber++;
            }

            if (parent.contains("left") && !id.contains("left"))
                currentLeftNumber--;
            else if (parent.contains("middle") && !id.contains("middle"))
                currentMiddleNumber--;
            else if (parent.contains("right") && !id.contains("right"))
                currentRightNumber--;

            playSfxAudio("place_object", false);
            moveObjectToPoint(object, bestPlacement.getWorldPosition(), 0.3f, false);
            containers.get(container.attributes().get("id")).add(object);
            containers.get(parent).remove(object);
        } else {
            action_returnObject(object);
        }

        setStatus(STATUS_WAITING_FOR_DRAG);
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

    public boolean action_isFeedingFinished() {
        return actionFinished;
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
        if (status() == STATUS_WAITING_FOR_DRAG) {
            if (action_isFeedingFinished()) {
                control2 = finger(0, 0, filterControls("red_button"), pt);
                if (control2 != null && control2.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> action_touchRedButton(control2));
                }
            } else if (!action_isFeedingFinished()) {
                control1 = finger(0, 0, filterControls("button_food"), pt);
                if (control1 != null && control1.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> action_touchYellowButton(control1));
                } else {
                    final OBControl obj = findTarget(pt);
                    if (obj != null) {
                        OBUtils.runOnOtherThread(() -> checkDragTarget(obj, pt));
                    }
                }
            }
        }

    }

    public void action_touchYellowButton(OBControl obj) throws Exception {
        if (obj == objectDict.get("button_food")) {
            if (currentLeftNumber == currentRightNumber && currentLeftNumber == currentMiddleNumber) {
                OBGroup obGroup = (OBGroup) obj;
                obGroup.objectDict.get("frame").hide();
                obGroup.objectDict.get("correct").show();
                obGroup.objectDict.get("wrong").hide();

                action_fin(obGroup);
            } else {
                OBGroup obGroup = (OBGroup) obj;
                obGroup.objectDict.get("frame").hide();
                obGroup.objectDict.get("correct").hide();
                obGroup.objectDict.get("wrong").show();
                action_fin(obGroup);
            }

        } else {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            playAudioQueuedScene("INCORRECT2", 0.3f, false);
            setStatus(STATUS_WAITING_FOR_DRAG);
        }
    }

    public void action_fin(OBGroup obj) {
        setStatus(STATUS_BUSY);

        actionFinished = true;

        OBUtils.runOnOtherThread(() -> {

            currentLeftNumber = containers.get("container_left").size();
            currentRightNumber = containers.get("container_right").size();
            currentMiddleNumber = containers.get("container_middle").size();

            AtomicInteger numberOfFinishedEatingDragons = new AtomicInteger();

            leftDragon.animateEatFood(containers.get("container_left"), () -> {
                if (currentLeftNumber != 0) {
                    stopAllAudio();
                    playSfxAudio("burp_1", false);
                    leftDragon.showMouthOpen();
                    waitSFX();
                }
                if (numberOfFinishedEatingDragons.addAndGet(1) == 3) {
                    waitForSecs(0.3f);
                    changeDragonExpressionAfterEating();
                    getReadyForNextScene(obj);
                }
            });
            middleDragon.animateEatFood(containers.get("container_middle"), () -> {
                if (currentMiddleNumber != 0) {
                    stopAllAudio();
                    playSfxAudio("burp_2", false);
                    middleDragon.showMouthOpen();
                    waitSFX();
                }
                if (numberOfFinishedEatingDragons.addAndGet(1) == 3) {
                    waitForSecs(0.3f);
                    changeDragonExpressionAfterEating();
                    getReadyForNextScene(obj);
                }
            });
            rightDragon.animateEatFood(containers.get("container_right"), () -> {
                if (currentRightNumber != 0) {
                    stopAllAudio();
                    playSfxAudio("burp_3", false);
                    rightDragon.showMouthOpen();
                    waitSFX();
                }
                if (numberOfFinishedEatingDragons.addAndGet(1) == 3) {
                    waitForSecs(0.3f);
                    changeDragonExpressionAfterEating();
                    getReadyForNextScene(obj);
                }
            });
        });
    }

    public void action_touchRedButton(OBControl obj) throws Exception {
        if (obj == objectDict.get("red_button")) {
            setStatus(STATUS_BUSY);
            actionFinished = false;
            playSfxAudio("button_open", true);
            nextScene();
        } else {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            playAudioQueuedScene("INCORRECT2", 0.3f, false);
            setStatus(STATUS_WAITING_FOR_DRAG);
        }
    }

    private void startScene(int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                this);
    }

    private void animateDropFoodsOnContainers() {
        List<OBAnim> dropAnimations = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            OBControl obj = objects.get(i);
            PointF objOriginalPosition = objectsOriginalPosition.get(i);

            dropAnimations.add(OBAnim.moveAnim(new PointF(obj.position().x,
                    objOriginalPosition.y), obj));
        }
        OBAnimationGroup.runAnims(
                dropAnimations,
                0.3f,
                true,
                OBAnim.ANIM_LINEAR,
                this
        );

        List<OBAnim> bounceAnimations = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            OBControl obj = objects.get(i);
            PointF objOriginalPosition = objectsOriginalPosition.get(i);

            bounceAnimations.add(OBAnim.moveAnim(new PointF(objOriginalPosition.x,
                    obj.position().y - 20f), obj));
        }
        OBAnimationGroup.runAnims(
                bounceAnimations,
                0.1f,
                true,
                OBAnim.ANIM_LINEAR,
                this
        );

        List<OBAnim> restAnimations = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            OBControl obj = objects.get(i);

            restAnimations.add(OBAnim.moveAnim(new PointF(obj.position().x,
                    obj.position().y + 20f), obj));
        }
        OBAnimationGroup.runAnims(
                restAnimations,
                0.1f,
                true,
                OBAnim.ANIM_LINEAR,
                this
        );
    }

    private void changeDragonExpressionAfterEating() {
        if (currentLeftNumber == currentRightNumber && currentLeftNumber == currentMiddleNumber) {
            // Foods have been shared fairly
            scoreNum += increment;
            label.setString(String.valueOf(scoreNum));

            leftDragon.setExpression(OC_Dragon.Expression.HAPPY);
            middleDragon.setExpression(OC_Dragon.Expression.HAPPY);
            rightDragon.setExpression(OC_Dragon.Expression.HAPPY);
        } else {
            // Foods have been shared unfairly
            int sum = currentLeftNumber + currentRightNumber + currentMiddleNumber;

            if (currentLeftNumber < sum / 3) {
                leftDragon.setExpression(OC_Dragon.Expression.ANGRY);
                leftDragon.animateRedSmoke(0.5f, false);
            } else {
                leftDragon.setExpression(OC_Dragon.Expression.HAPPY);
                leftDragon.animateYellowSmoke(0.5f, false);
            }

            if (currentMiddleNumber < sum / 3) {
                middleDragon.setExpression(OC_Dragon.Expression.ANGRY);
                middleDragon.animateRedSmoke(0.5f, false);
            } else {
                middleDragon.setExpression(OC_Dragon.Expression.HAPPY);
                middleDragon.animateYellowSmoke(0.5f, false);
            }

            if (currentRightNumber < sum / 3) {
                rightDragon.setExpression(OC_Dragon.Expression.ANGRY);
                rightDragon.animateRedSmoke(0.5f, false);
            } else {
                rightDragon.setExpression(OC_Dragon.Expression.HAPPY);
                rightDragon.animateYellowSmoke(0.5f, false);
            }
        }
    }

    private void getReadyForNextScene(OBGroup obj) throws Exception {
        obj.objectDict.get("correct").hide();
        obj.objectDict.get("wrong").hide();
        obj.objectDict.get("frame").show();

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

        setStatus(STATUS_WAITING_FOR_DRAG);

        leftDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        middleDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
        rightDragon.setExpression(OC_Dragon.Expression.NEUTRAL);
    }
}
