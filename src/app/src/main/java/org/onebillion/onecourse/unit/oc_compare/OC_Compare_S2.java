package org.onebillion.onecourse.unit.oc_compare;

import android.graphics.Color;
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
 * Created by Mohammad Hanifi
 */
public class OC_Compare_S2 extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> dashes = new ArrayList<>();
    private List<OBControl> startObjects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private OBControl draggingObject;
    private int correctAnswersCount = 0;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        for (OBControl con : objects) {
            con.hide();
            detachControl(con);
        }
        for (OBControl con : dashes) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        detachControls(filterControls("padder"));
        detachControls(filterControls("dash_[2-9]"));

        objects.clear();
        objects.addAll(sortedFilteredControls("obj_.*"));

        dashes.clear();
        dashes.addAll(sortedFilteredControls("dash_.*"));

        startObjects.clear();
        for (OBControl obj : objects) {
            startObjects.add(obj.copy());
        }

        for (int i = 1 ; i <= objects.size() ; i++) {
            OBControl dash = objectDict.get("dash_" + i);
            OBControl obj = objectDict.get("obj_" + i);
            OBControl target = new OBControl();
            target.setFrame(new RectF(
                    dash.left(),
                    dash.top() - obj.width(),
                    dash.right(),
                    dash.top()
            ));
            targets.add(target);

            target.setBackgroundColor(Color.GREEN);
            attachControl(target);
        }

        correctAnswersCount = 0;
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
            draggingObject = finger(0, 0,
                    filterControls(String.format("obj_[%s-9]", correctAnswersCount + 1)), pt);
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

            if (RectF.intersects(
                    targets.get(correctAnswersCount).frame(), draggingObject.frame())) {
                if (draggingObject == objects.get(correctAnswersCount)) {
                    moveObjects(
                            Collections.singletonList(draggingObject),
                            targets.get(correctAnswersCount).position(),
                            -1,
                            OBAnim.ANIM_EASE_IN_EASE_OUT
                    );

                    correctAnswersCount += 1;

                    if (correctAnswersCount == objects.size()) {
                        gotItRightBigTick(true);
                        waitForSecs(0.3f);
                        nextScene();
                    } else {
                        gotItRightBigTick(false);
                        setStatus(STATUS_WAITING_FOR_DRAG);
                    }

                    attachControl(objectDict.get("dash_" + (correctAnswersCount + 1)));
                } else {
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

            } else {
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

    private void demo2a() throws Exception {
        loadPointer(POINTER_LEFT);

        OBControl obj1 = objectDict.get("obj_1");
        float obj1x = Float.parseFloat((String) obj1.attributes().get("x"));
        float obj1y = Float.parseFloat((String) obj1.attributes().get("y"));
        float obj1width = Float.parseFloat((String) obj1.attributes().get("width"));

        OBControl obj2 = objectDict.get("obj_2");
        float obj2x = Float.parseFloat((String) obj2.attributes().get("x"));
        float obj2y = Float.parseFloat((String) obj2.attributes().get("y"));
        float obj2width = Float.parseFloat((String) obj2.attributes().get("width"));

        OBControl obj3 = objectDict.get("obj_3");
        float obj3x = Float.parseFloat((String) obj3.attributes().get("x"));
        float obj3y = Float.parseFloat((String) obj3.attributes().get("y"));
        float obj3width = Float.parseFloat((String) obj3.attributes().get("width"));

        OBControl dash2 = objectDict.get("dash_2");
        OBControl dash3 = objectDict.get("dash_3");

        // point to the first circle
        playAudioScene("DEMO",0,false);
        movePointerToPoint(
                OB_Maths.locationForRect(obj1x + (obj1width / 2), 0.65f + obj1y, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        playAudioScene("DEMO",1,true);

        // move the first circle
        movePointerToPoint(
                OB_Maths.locationForRect(obj1x + (obj1width / 2), 0.58f + obj1y, this.bounds()),
                -67,0.5f,true);
        movePointerToPointWithObject(
                obj1,
                targets.get(0).position(),
                -67,0.5f,true);
        playSFX("click");
        waitSFX();

        // show the second dash
        attachControl(dash2);

        // point to the second circle
        movePointerToPoint(
                OB_Maths.locationForRect(obj2x + (obj2width / 2), 0.65f + obj2y, this.bounds()),
                -67,0.5f,true);
        playAudioScene("DEMO2",0,true);

        // move the second circle
        movePointerToPoint(
                OB_Maths.locationForRect(obj2x + (obj2width / 2), 0.58f + obj2y, this.bounds()),
                -67,0.5f,true);
        movePointerToPointWithObject(
                obj2,
                targets.get(1).position(),
                -67,0.5f,true);
        playSFX("click");
        waitSFX();

        // show the third dash
        attachControl(dash3);

        // point to the third circle
        movePointerToPoint(
                OB_Maths.locationForRect(obj3x + (obj3width / 2), 0.85f + obj3y, this.bounds()),
                -67,0.5f,true);
        playAudioScene("DEMO3",0,true);

        // move the third circle
        movePointerToPoint(
                OB_Maths.locationForRect(obj3x + (obj3width / 2), 0.68f + obj3y, this.bounds()),
                -67,0.5f,true);
        movePointerToPointWithObject(
                obj3,
                targets.get(2).position(),
                -67,0.5f,true);
        playSFX("click");
        waitSFX();

        // move pointer aside
        movePointerToPoint(
                OB_Maths.locationForRect(0.80f, 0.45f, this.bounds()),
                -67,0.5f,false);
        playAudioScene("DEMO4",0,true);

        // move pointer out
        movePointerToPoint(
                OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67,0.5f,true);

        thePointer.hide();
        waitForSecs(0.3);

        nextScene();
    }

    private PointF getStartingObjectPosition() {
        return startObjects.get(
              Integer.parseInt(((String) draggingObject.attributes().get("id")).substring(4)) - 1
        ).position();
    }
}
