package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by zahra hosseini
 */
public class OC_Where_S1l extends OC_SectionController {

    private final List<OBControl> objects = new ArrayList<>();
    private final List<OBControl> startObjects = new ArrayList<>();
    private final List<OBControl> targets = new ArrayList<>();
    private final List<OBControl> cupboardDestinations = new ArrayList<>();
    private final List<OBControl> tableDestinations = new ArrayList<>();
    private OBControl draggingObject;
    private OBControl cupboard;
    private OBControl table;
    private int correctAnswersCount = 0;
    private String currentScene;


    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(sortedFilteredControls("obj.*"));
        for (OBControl obj : objects) {
            obj.setAnchorPoint(0.5f, 1f);
            startObjects.add(obj.copy());
        }

        cupboardDestinations.addAll(filterControls("shelf.*"));
        tableDestinations.addAll(filterControls("table.*"));
        cupboard = objectDict.get("cupboard");
        table = objectDict.get("table");
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        super.setSceneXX(scene);
        currentScene = scene;

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }
        correctAnswersCount = 0;
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo1l);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING)
            draggingObject.setPosition(OB_Maths.AddPoints(pt, dragOffset));
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (currentScene.equals("1l")) {
            if (status() == STATUS_AWAITING_CLICK) {
                final OBControl control = finger(0, 0, filterControls("cupboard"), pt);
                if (control != null && control.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> checkCupboardDoor(control));
                }
            }
        } else if (currentScene.equals("1r")) {
            if (status() == STATUS_WAITING_FOR_DRAG) {
                draggingObject = finger(0, 0, targets, pt);
                if (draggingObject != null) {
                    OBUtils.runOnOtherThread(() -> {
                        setStatus(STATUS_DRAGGING);
                        draggingObject.setZPosition(13);
                        dragOffset = OB_Maths.DiffPoints(draggingObject.position(), pt);
                    });
                }
            }
        } else {
            if (status() == STATUS_WAITING_FOR_DRAG) {
                draggingObject = finger(0, 0, objects, pt);
                if (draggingObject != null) {
                    OBUtils.runOnOtherThread(() -> {
                        setStatus(STATUS_DRAGGING);
                        draggingObject.setZPosition(13);
                        dragOffset = OB_Maths.DiffPoints(draggingObject.position(), pt);
                    });
                }
            }
        }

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

            if (currentScene.equals("1r")) {
                if (RectF.intersects(table.frame(), draggingObject.frame())) {
                    correctAnswer1r(
                            OBMisc.nearestControlToPoint(tableDestinations,
                                    draggingObject.position())
                    );
                    draggingObject = null;
                    return;
                }
            } else {
                if (draggingObject == targets.get(0)) {
                    if (RectF.intersects(cupboard.frame(), draggingObject.frame())) {
                        if (draggingObject.attributes().get("dest").toString().equals("cupboard")) {
                            correctAnswer(
                                    OBMisc.nearestControlToPoint(cupboardDestinations,
                                            draggingObject.position())
                            );
                            draggingObject = null;
                            return;
                        }
                    } else if (RectF.intersects(table.frame(), draggingObject.frame())) {
                        if (draggingObject.attributes().get("dest").toString().equals("table")) {
                            correctAnswer(OBMisc.nearestControlToPoint(tableDestinations,
                                    draggingObject.position()));
                            draggingObject = null;
                            return;
                        }
                    }
                }
            }

            wrongAnswer();
            draggingObject = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startScene(int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                this);
    }

    private void demo1l() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()),
                -10, 0.5f, true);
        waitAudio();

        thePointer.hide();
        waitForSecs(0.3);

        startScene(STATUS_AWAITING_CLICK);
    }

    private PointF getStartingObjectPosition() {
        for (OBControl obj : startObjects) {
            if (obj.attributes().get("id").equals(draggingObject.attributes().get("id"))) {
                return obj.position();
            }
        }
        return null;
    }

    private void correctAnswer(OBControl destination) throws Exception {
        float x = draggingObject.position().x;
        if (x < destination.frame().left) {
            x = destination.frame().left + draggingObject.width() / 2;
        } else if (x > destination.frame().right) {
            x = destination.frame().right - draggingObject.width() / 2;
        }
        moveObjects(
                Collections.singletonList(draggingObject),
                new PointF(x, destination.position().y),
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );
        fixObjectPosition(draggingObject, destination);
        String id = draggingObject.attributes().get("id").toString();
        for (OBControl obControl : startObjects) {
            if (obControl.attributes().get("id").equals(id))
                obControl.setPosition(draggingObject.position());
        }

        gotItRightBigTick(true);
        waitForSecs(0.3f);
        nextScene();
    }

    private void correctAnswer1r(OBControl destination) throws Exception {
        float x = draggingObject.position().x;
        if (x < destination.frame().left) {
            x = destination.frame().left + draggingObject.width() / 2;
        } else if (x > destination.frame().right) {
            x = destination.frame().right - draggingObject.width() / 2;
        }
        moveObjects(
                Collections.singletonList(draggingObject),
                new PointF(x, destination.position().y),
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );
        fixObjectPosition(draggingObject, destination);
        gotItRightBigTick(false);
        waitForSecs(0.3f);

        correctAnswersCount++;

        if (correctAnswersCount == targets.size()) {
            gotItRightBigTick(true);
            waitForSecs(0.3f);
            nextScene();
        } else {
            setStatus(STATUS_WAITING_FOR_DRAG);
        }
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

    private void checkCupboardDoor(OBControl control) {
        setStatus(STATUS_BUSY);

        OBGroup closedDoors = (OBGroup) objectDict.get("cb_closeddoors");
        OBGroup halfOpenDoors = (OBGroup) objectDict.get("cb_halfopendoors");
        OBGroup openDoors = (OBGroup) objectDict.get("cb_opendoors");

        boolean isAnswerCorrect = targets.get(0).settings.toString().contains(
                control.settings.toString());

        if (isAnswerCorrect) {
            OBAnim anim = new OBAnimBlock() {
                @Override
                public void runAnimBlock(float frac) {
                    if (frac == 0f) {
                        attachControl(closedDoors);
                        closedDoors.show();
                        detachControl(halfOpenDoors);
                        halfOpenDoors.hide();
                        detachControl(openDoors);
                        openDoors.hide();
                    } else if (frac == 0.5f) {
                        detachControl(closedDoors);
                        closedDoors.hide();
                        detachControl(halfOpenDoors);
                        halfOpenDoors.show();
                        attachControl(openDoors);
                        openDoors.show();
                    } else if (frac == 1f) {
                        detachControl(closedDoors);
                        closedDoors.hide();
                        detachControl(halfOpenDoors);
                        halfOpenDoors.hide();
                        attachControl(openDoors);
                        openDoors.show();
                    }

                }
            };
            OBAnimationGroup.runAnims(Collections.singletonList(anim), 1f, true,
                    OBAnim.ANIM_EASE_IN_EASE_OUT, this);

            nextScene();
        }
    }

    private void fixObjectPosition(OBControl object, OBControl container) {
        String moveDirection;
        if (object.position().x <= container.position().x) {
            moveDirection = "right";
        } else {
            moveDirection = "left";
        }
        fixObjectPosition(object, moveDirection);
    }

    private void fixObjectPosition(OBControl object, String moveDirection) {
        List<OBControl> otherObjects = new ArrayList<>(objects);
        otherObjects.remove(object);
        OBControl nearestObject = OBMisc.nearestControlToPoint(otherObjects, object.position());
        if (RectF.intersects(object.frame(), nearestObject.frame())) {
            float difference;
            if (moveDirection.equals("left")) {
                difference = object.right() - nearestObject.left();
                moveObjects(
                        Collections.singletonList(object),
                        new PointF(object.position().x - difference, object.position().y),
                        -1,
                        OBAnim.ANIM_EASE_IN_EASE_OUT
                );
            } else {
                difference = nearestObject.right() - object.left();
                moveObjects(
                        Collections.singletonList(object),
                        new PointF(object.position().x + difference, object.position().y),
                        -1,
                        OBAnim.ANIM_EASE_IN_EASE_OUT
                );
            }
            fixObjectPosition(object, moveDirection);
        }
    }
}