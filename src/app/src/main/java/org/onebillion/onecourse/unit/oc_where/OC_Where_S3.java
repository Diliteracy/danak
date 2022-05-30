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
 * Created by zahra hosseini
 */
public class OC_Where_S3 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> topPlaceHolders = new ArrayList<>();
    private List<OBControl> middlePlaceHolders = new ArrayList<>();
    private List<OBControl> bottomPlaceHolders = new ArrayList<>();
    private OBControl draggingObject;
    private OBControl shelf1, shelf2, shelf3;
    private PointF initialPosition = new PointF();


    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(filterControls("obj_.*"));

        for (OBControl con : sortedFilteredControls("placeholder_.*")) {
            switch (con.attributes().get("dest").toString()) {
                case "top":
                    topPlaceHolders.add(con);
                    break;
                case "middle":
                    middlePlaceHolders.add(con);
                    break;
                case "bottom":
                    bottomPlaceHolders.add(con);
                    break;
            }
        }
        for (OBControl con : Iterables.concat(topPlaceHolders, middlePlaceHolders, bottomPlaceHolders)) {
            con.hide();
            detachControl(con);
        }

        shelf1 = objectDict.get("shelf1");
        shelf2 = objectDict.get("shelf2");
        shelf3 = objectDict.get("shelf3");

        initialPosition = OB_Maths.locationForRect(0.85f, 0.70f, this.bounds());

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        super.setSceneXX(scene);


        if (eventAttributes.get("target") != null) {
            target = objectDict.get(eventAttributes.get("target"));
            attachControl(target);
            target.setPosition(initialPosition);
            target.show();
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo3a);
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
            draggingObject = finger(0, 0, Collections.singletonList(target), pt);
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
                if (draggingObject.attributes().get("dest").equals("top")) {
                    if (RectF.intersects(shelf1.frame(), draggingObject.frame())) {
                        correctAnswer(draggingObject.attributes().get("dest").toString());
                        draggingObject = null;
                        return;

                    }
                } else if (draggingObject.attributes().get("dest").equals("middle")) {
                    if (RectF.intersects(shelf2.frame(), draggingObject.frame())) {
                        correctAnswer(draggingObject.attributes().get("dest").toString());
                        draggingObject = null;
                        return;

                    }
                } else if (draggingObject.attributes().get("dest").equals("bottom")) {
                    if (RectF.intersects(shelf3.frame(), draggingObject.frame())) {
                        correctAnswer(draggingObject.attributes().get("dest").toString());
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

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_WAITING_FOR_DRAG),
                this);
    }

    private void demo3a() throws Exception {
        loadPointer(POINTER_LEFT);

        // look at the shelves
        movePointerToPoint(
                OB_Maths.locationForRect(0.85f, 0.7f, this.bounds()),
                -35, 0.5f, true);
        waitAudio();
        playAudioScene("DEMO", 0, true);


        // point to top shelf
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.3f, this.bounds()),
                -35, 0.5f, true);
        playAudioScene("DEMO2", 0, true);


        // point to middle shelf
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()),
                -35, 0.5f, true);
        playAudioScene("DEMO4", 0, true);


        // point to bottom shelf
        movePointerToPoint(
                OB_Maths.locationForRect(0.5f, 0.70f, this.bounds()),
                -35, 0.5f, true);
        playAudioScene("DEMO3", 0, true);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }
    private void correctAnswer(String dest) throws Exception {
        OBControl placeHolder = null;
        switch (dest) {
            case "top":
                placeHolder = OBMisc.nearestControlToPoint(topPlaceHolders,
                        draggingObject.position());
                topPlaceHolders.remove(placeHolder);
                break;
            case "middle":
                placeHolder = OBMisc.nearestControlToPoint(middlePlaceHolders,
                        draggingObject.position());
                middlePlaceHolders.remove(placeHolder);
                break;
            case "bottom":
                placeHolder = OBMisc.nearestControlToPoint(bottomPlaceHolders,
                        draggingObject.position());
                bottomPlaceHolders.remove(placeHolder);
                break;
        }
        PointF destination = placeHolder.position();
        moveObjects(
                Collections.singletonList(draggingObject),
                destination,
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );
        draggingObject.setZPosition(3);

        gotItRightBigTick(true);
        waitForSecs(0.3f);
        nextScene();
    }

    private void wrongAnswer() throws Exception {
        moveObjects(
                Collections.singletonList(draggingObject),
                initialPosition,
                -1,
                OBAnim.ANIM_EASE_IN_EASE_OUT
        );
        draggingObject.setZPosition(3);

        gotItWrongWithSfx();
        waitSFX();
        setStatus(STATUS_WAITING_FOR_DRAG);
        playAudioQueuedScene("INCORRECT", 0.3f, false);
    }

    @Override
    public void fin() {
        try {
            waitForSecs(0.3f);
            goToCard(OC_Where_S3h.class, (String) params, false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}