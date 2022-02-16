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
public class OC_Where_S3 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> startObjects = new ArrayList<>();
    private List<OBControl> placeHolders = new ArrayList<>();
    private OBControl draggingObject;
    private OBControl shelf1;
    private OBControl shelf2;
    private OBControl shelf3;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        objects.addAll(filterControls("obj_.*"));
        for (OBControl obj : objects) {
            startObjects.add(obj.copy());
            detachControl(obj);
            obj.hide();
        }
        placeHolders.addAll(filterControls("placeholder_.*"));
        for (OBControl con : placeHolders) {
            con.hide();
            detachControl(con);
        }

        shelf1 = objectDict.get("shelf1");
        shelf2 = objectDict.get("shelf2");
        shelf3 = objectDict.get("shelf3");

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
                if (target.textureKey.contains("oranges") || target.textureKey.contains("flowers")) {
                    if (RectF.intersects(shelf1.frame(), draggingObject.frame())) {
                        correctAnswer();
                        draggingObject = null;
                        return;

                    }
                } else if (target.textureKey.contains("picture") || target.textureKey.contains("book")) {
                    if (RectF.intersects(shelf2.frame(), draggingObject.frame())) {
                        correctAnswer();
                        draggingObject = null;
                        return;

                    }
                } else if (target.textureKey.contains("car") || target.textureKey.contains("crayons")) {
                    if (RectF.intersects(shelf3.frame(), draggingObject.frame())) {
                        correctAnswer();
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

    public void demo3b() throws Exception {
        runDemo();
    }

    public void demo3c() throws Exception {
        runDemo();
    }

    public void demo3d() throws Exception {
        runDemo();
    }

    public void demo3e() throws Exception {
        runDemo();
    }

    public void demo3f() throws Exception {
        runDemo();
    }

    public void demo3g() throws Exception {
        runDemo();
    }

    private void runDemo() throws Exception {
        target = objectDict.get(eventAttributes.get("target"));
        attachControl(target);
        target.setPosition(OB_Maths.locationForRect(0.85f, 0.70f, this.bounds()));
        target.show();

        playAudioScene("PROMPT", 0, true);

        playAudioScene("PROMPT", 1, true);
        waitForSecs(2.5);

        startScene();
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