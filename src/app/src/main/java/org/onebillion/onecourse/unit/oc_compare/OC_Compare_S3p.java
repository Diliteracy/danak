package org.onebillion.onecourse.unit.oc_compare;

import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Compare_S3p extends OC_SectionController {
    private List<OBControl> objects = new ArrayList<>();
    private List<OBControl> orderedObjects = new ArrayList<>();
    private List<OBControl> targets = new ArrayList<>();
    private List<Float> objectsLocations = new ArrayList<>();
    private float objectsBottomLocation = 0f;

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
        for (OBControl con : orderedObjects) {
            con.hide();
            detachControl(con);
        }
        super.setSceneXX(scene);
        objects.clear();
        objects.addAll(zPositionSortedFilteredControls("obj_.*"));

        orderedObjects.clear();
        orderedObjects.addAll(sortedFilteredControls("obj_.*"));

        targets.clear();
        if (eventAttributes.get("target") != null) {
            String[] targetNames = eventAttributes.get("target").split(",");
            for (String target : targetNames) {
                targets.add(objectDict.get(target));
            }
        }

        objectsBottomLocation = objectDict.get("obj_1").bottom();

        objectsLocations.clear();
        for (int i = 0 ; i < objects.size() ; i++) {
            OBControl obj = objects.get(i);
            obj.setAnchorPoint(new PointF(0.5f, 1));
            PointF loc = OC_Generic.copyPoint(obj.position());
            loc.y = objectsBottomLocation;
            objectsLocations.add(loc.x);
            obj.setPosition(loc);
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo3p);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if(status() == STATUS_WAITING_FOR_DRAG) {
            final OBControl object = finger(0,0,filterControls("obj_.*"),pt);
            if(object !=null) {
                setStatus(STATUS_BUSY);
                OBUtils.runOnOtherThread(() -> checkObjectDrag((OBGroup)object, pt));
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING)
            target.setPosition(OB_Maths.AddPoints(pt, dragOffset));
    }

    @Override
    public void touchUpAtPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            setStatus(STATUS_BUSY);
            final OBGroup object = (OBGroup) target;
            target = null;
            OBUtils.runOnOtherThread(() -> checkObjectDrop(object));
        }
    }

    private void checkObjectDrag(OBGroup object, PointF pt) {
        object.setProperty("start_loc", OC_Generic.copyPoint(object.position()));
        OBMisc.prepareForDragging(object,pt,this);
        setStatus(STATUS_DRAGGING);
    }

    private void checkObjectDrop(OBGroup object) throws Exception {
        boolean swapPossible = false;
        int rightPlace = orderedObjects.indexOf(object);
        if (rightPlace == 0) {
            List<OBControl> objs = filterControls("obj_.*");
            objs.remove(object);
            OBControl cont = OBMisc.nearestControlToPoint(objs, object.position());
            if (cont == objects.get(rightPlace))
                swapPossible = true;
        } else {
            swapPossible = (rightPlace < objects.size())
                    && (objects.get(rightPlace).position().x > object.position().x)
                    && (objects.get(rightPlace - 1).position().x < object.position().x);
        }

        if (swapPossible) {
            playAudio("click");
            reorderObjects(object, objects.get(rightPlace));
            waitForSecs(0.3f);
            if (numberOfWrongPlacedObjects() == 0) {
                gotItRightBigTick(true);
                waitForSecs(0.4f);
                nextScene();
            } else {
                gotItRight();
                setStatus(STATUS_WAITING_FOR_DRAG);
            }
        } else {
            gotItWrongWithSfx();
            moveControlBack(object);
            waitSFX();
            setStatus(STATUS_WAITING_FOR_DRAG);
            playAudioQueuedScene("INCORRECT", 0.3f, false);
        }
    }

    private void reorderObjects(OBGroup object, OBControl nearest) throws Exception {
        objects.remove(object);
        objects.add(objects.indexOf(nearest), object);
        List<OBAnim> arr = new ArrayList<>();
        for(int i = 0; i < objects.size(); i++) {
            PointF destLoc = new PointF(objectsLocations.get(i), objectsBottomLocation);
            OBGroup con = (OBGroup) objects.get(i);

            if(destLoc.x != con.position().x) {
                arr.add(OBAnim.moveAnim(destLoc,con));
            }
        }
        playSfxAudio("drop",false);
        OBAnimationGroup.runAnims(arr,0.3,true,OBAnim.ANIM_EASE_IN_EASE_OUT,this);
        object.setZPosition(object.zPosition() - 10);
        fixObjectsPosition();
    }

    private void moveControlBack(OBControl targ) {
        OBAnimationGroup.runAnims(
                Collections.singletonList(
                        OBAnim.moveAnim((PointF)targ.propertyValue("start_loc"), targ)
                ),
                0.25f,
                true,
                OBAnim.ANIM_EASE_IN_EASE_OUT,
                this
        );
        targ.setZPosition(targ.zPosition() - 10);
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_WAITING_FOR_DRAG),
                this);
    }

    private void demo3p() throws Exception {
        OBControl obj1 = objectDict.get("obj_1");
        OBControl obj2 = objectDict.get("obj_2");
        OBControl obj3 = objectDict.get("obj_3");

        loadPointer(POINTER_LEFT);

        // now look
        playAudioScene("DEMO",0,false);
        movePointerToPoint(OB_Maths.locationForRect(0.92f, 0.79f, this.bounds()),
                -67,0.5f,true);
        waitAudio();
        waitForSecs(0.3f);

        // point to smallest child
        movePointerToPoint(OB_Maths.locationForRect(0.88f, 0.62f, this.bounds()),
                -67,0.5f,true);
        playAudioScene("DEMO2",0,true);
        waitForSecs(0.3f);

        // move smallest child to right place
        obj1.setZPosition(obj1.zPosition() + 10);
        movePointerToPointWithObject(obj1, obj3.position(), -67, 1f, true);
        playAudio("click");
        reorderObjects((OBGroup) obj1, obj3);
        waitForSecs(0.5f);

        // point to second smallest child
        movePointerToPoint(OB_Maths.locationForRect(0.64f, 0.62f, this.bounds()),
                -67,0.5f,true);
        playAudioScene("DEMO3",0,true);
        waitForSecs(0.3f);

        // move second smallest child to right place
        obj2.setZPosition(obj2.zPosition() + 10);
        movePointerToPointWithObject(obj2, obj3.position(), -67, 1f, true);
        playAudio("click");
        reorderObjects((OBGroup) obj2, obj3);
        waitForSecs(0.3f);

        // move out
        movePointerToPoint(OB_Maths.locationForRect(1.1f, 1.1f, this.bounds()),
                -67,0.5f,true);
        thePointer.hide();

        playAudioScene("DEMO4",0,true);

        waitForSecs(0.3);

        nextScene();
    }

    private int numberOfWrongPlacedObjects() {
        int result = 0;
        for (int i = 0 ; i < objects.size() ; i++) {
            if (objects.get(i) != orderedObjects.get(i)) {
                result += 1;
            }
        }
        return result;
    }

    private void fixObjectsPosition() {
        for (int i = 0 ; i < objects.size() - 1 ; i++) {
            if (RectF.intersects(objects.get(i).frame(), objects.get(i + 1).frame())) {
                float difference = Math.abs(objects.get(i + 1).position().x
                        - (objects.get(i).position().x + objects.get(i).width()));
                objects.get(i + 1).moveToPoint(
                        new PointF(objects.get(i + 1).position().x + difference + 50,
                                objects.get(i + 1).position().y),
                        0.2f,
                        true);
                fixObjectsPosition();
            }
        }
    }
}
