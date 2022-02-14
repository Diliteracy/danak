package org.onebillion.onecourse.unit.oc_where;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import com.google.common.collect.Iterables;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Where_S6h extends OC_SectionController {
    private final List<OBControl> objects = new ArrayList<>();
    private final List<OBControl> startObjects = new ArrayList<>();
    private final List<OBControl> cells = new ArrayList<>();
    private OBControl topDestination;
    private OBControl bottomDestination;
    private OBControl draggingObject;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(sortedFilteredControls("obj_.*"));
        for (OBControl obj : objects) {
            startObjects.add(obj.copy());
        }

        cells.addAll(sortedFilteredControls("hot.*"));

        topDestination = objectDict.get("desttop");
        bottomDestination = objectDict.get("destbottom");

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        super.setSceneXX(scene);

        if (eventAttributes.get("target") != null) {
            target = objectDict.get(eventAttributes.get("target"));
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6h);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if(status() == STATUS_DRAGGING) {
            draggingObject.setPosition(OB_Maths.AddPoints(pt, dragOffset));
        }
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            draggingObject = finger(0, 0, filterControls("obj_.*"), pt);
            if (draggingObject != null) {
                OBUtils.runOnOtherThread(() -> {
                    setStatus(STATUS_DRAGGING);
                    draggingObject.setZPosition(13);
                    dragOffset = OB_Maths.DiffPoints(draggingObject.position(), pt);
                });
            }
        }
    }

    @Override
    public void touchUpAtPoint(final PointF pt,View v) {
        if(status()  == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(() -> checkDragAtPoint(pt));
        }
    }

    @Override
    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);

            if (draggingObject == target) {
                for (OBControl cell : cells) {
                    if (RectF.intersects(cell.frame(), draggingObject.frame())) {
                        if (draggingObject.attributes().get("dest").toString()
                                .equals(cell.attributes().get("id").toString())) {
                            correctAnswer(cell);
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

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_WAITING_FOR_DRAG),
                this);
    }

    private void demo6h() throws Exception {
        loadPointer(POINTER_LEFT);

        OBControl orangeOval = objectDict.get("obj_oval");
        PointF orangeOvalStartPosition = orangeOval.copy().position();
        OBControl cell7 = objectDict.get("hot7");

        // now you have
        playAudioScene("DEMO",0,false);
        movePointerToPoint(OB_Maths.locationForRect(0.5f, 0.9f, this.bounds()),
                -10,0.5f,true);
        waitAudio();

        // like this
        playAudioScene("DEMO2",0,true);
        movePointerToPoint(OB_Maths.locationForRect(0.8f, 0.43f, this.bounds()),
                -10,0.6f,true);
        movePointerToPointWithObject(
                orangeOval,
                cell7.position(),
                -10,0.7f,true);
        waitForSecs(0.5f);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(0.6f, 1.1f, this.bounds()),
                -10,0.5f,true);

        moveObjects(
                Collections.singletonList(orangeOval),
                orangeOvalStartPosition,
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }

    private PointF getStartingObjectPosition() {
        for (OBControl obj : startObjects) {
            if (obj.attributes().get("id").equals(draggingObject.attributes().get("id"))) {
                return obj.position();
            }
        }
        return null;
    }

    private void correctAnswer(OBControl cell) throws Exception {
        PointF destination = cell.position();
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
}
