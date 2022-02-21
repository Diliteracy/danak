package org.onebillion.onecourse.unit.oc_where;

import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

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
 * Created by zahra hosseini
 */
public class OC_Where_S5n extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> startObjects = new ArrayList<>();
    private List<OBControl> placeHolders = new ArrayList<>();
    private OBControl destination;
    private OBControl draggingObject;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("masterb");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();

        objects.addAll(sortedFilteredControls("obj_.*"));
        objects.addAll(sortedFilteredControls("kid_.*"));
        for (OBControl obj : objects) {
            startObjects.add(obj.copy());
        }
        placeHolders.addAll(sortedFilteredControls("placeholder_.*"));
        for (OBControl con : placeHolders) {
            con.hide();
            detachControl(con);
        }

        destination = objectDict.get("dest");

        if (eventAttributes.get("target") != null) {
            target = objectDict.get(eventAttributes.get("target"));
            target.setPosition(OB_Maths.locationForRect(
                    0.90f,
                    0.58f,
                    this.bounds()));

        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::startScene);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING)
            draggingObject.setPosition(OB_Maths.AddPoints(pt, dragOffset));
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            draggingObject = finger(0, 0, filterControls("kid_.*"), pt);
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
    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            OBUtils.runOnOtherThread(() -> checkDragAtPoint(pt));
        }
    }

    @Override
    public void checkDragAtPoint(PointF pt) {
        try {
            setStatus(STATUS_CHECKING);

            if (draggingObject == target) {
                if (RectF.intersects(destination.frame(), draggingObject.frame())) {
                        correctAnswer();
                        draggingObject = null;
                        return;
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

    private PointF getStartingObjectPosition() {
        for (OBControl obj : startObjects) {
            if (obj.attributes().get("id").equals(draggingObject.attributes().get("id"))) {
                return obj.position();
            }
        }
        return null;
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
}