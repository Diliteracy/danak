package org.onebillion.onecourse.unit.oc_where;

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
public class OC_Where_S2 extends OC_SectionController {
    private final List<OBControl> objects = new ArrayList<>();
    private final List<OBControl> startObjects = new ArrayList<>();
    private final List<OBControl> topPlaceHolders = new ArrayList<>();
    private final List<OBControl> bottomPlaceHolders = new ArrayList<>();
    private OBControl topDestination;
    private OBControl bottomDestination;
    private OBControl draggingObject;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(sortedFilteredControls("obj_.*"));
        for (OBControl obj : objects) {
            startObjects.add(obj.copy());
        }
        for (OBControl con : sortedFilteredControls("placeholder_.*")) {
            if (con.attributes().get("dest").toString().equals("top")) {
                topPlaceHolders.add(con);
            } else {
                bottomPlaceHolders.add(con);
            }
        }
        for (OBControl con : Iterables.concat(topPlaceHolders, bottomPlaceHolders)) {
            con.hide();
            detachControl(con);
        }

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
        OBUtils.runOnOtherThread(this::demo2a);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if(status() == STATUS_DRAGGING)
            draggingObject.setPosition(OB_Maths.AddPoints(pt, dragOffset));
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
                if (RectF.intersects(topDestination.frame(), draggingObject.frame())) {
                    if (draggingObject.attributes().get("dest").toString().equals("top")) {
                        correctAnswer(true);
                        draggingObject = null;
                        return;
                    }
                } else if (RectF.intersects(bottomDestination.frame(), draggingObject.frame())) {
                    if (draggingObject.attributes().get("dest").toString().equals("bottom")) {
                        correctAnswer(false);
                        draggingObject = null;
                        return;
                    }
                }
            }

            wrongAnswer();
            draggingObject = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void fin() {
        try {
            waitForSecs(0.3f);
            goToCard(OC_Where_S2j.class, (String) params,false);
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_WAITING_FOR_DRAG),
                this);
    }

    private void demo2a() throws Exception {
        loadPointer(POINTER_LEFT);

        // point to the yellow jug
        playAudioScene("DEMO",0,false);
        movePointerToPoint(
                OB_Maths.locationForRect(0.3f, 0.4f, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        playAudioScene("DEMO2",0,true);

        // point to the bag
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.8f, this.bounds()),
                -67,0.5f,true);
        playAudioScene("DEMO3",0,true);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67,0.5f,true);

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

    private void correctAnswer(boolean isTopOfTable) throws Exception {
        OBControl placeHolder;
        if (isTopOfTable) {
            placeHolder = OBMisc.nearestControlToPoint(topPlaceHolders, draggingObject.position());
            topPlaceHolders.remove(placeHolder);
        } else {
            placeHolder = OBMisc.nearestControlToPoint(bottomPlaceHolders, draggingObject.position());
            bottomPlaceHolders.remove(placeHolder);
        }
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
