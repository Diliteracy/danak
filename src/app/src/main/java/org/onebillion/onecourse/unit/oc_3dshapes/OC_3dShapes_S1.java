package org.onebillion.onecourse.unit.oc_3dshapes;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.os.SystemClock;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.widget.OBPath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Created by Mohammad Hanifi
 */
public class OC_3dShapes_S1 extends OC_SectionController {

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        OBUtils.runOnOtherThread(() -> setScene(currentEvent()));
    }

    @Override
    public void setSceneXX(String scene) {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        super.setSceneXX(scene);

        OBControl obj3d = objectDict.get("obj3d");
        if (obj3d != null) {
            obj3d.setRight(obj3d.right() + this.bounds().width());
        }

        OBControl obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
            detachControl(obj2d);
        }
    }

    public void setScene1c() {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        loadEvent("1c");

        OBControl obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
        }
    }

//    @Override
//    public void start() {
//        OBUtils.runOnOtherThread(this::demo1b);
//    }
//
//    @Override
//    public void doMainXX() throws Exception {
////        startScene();
//    }


    public void demo1b() throws Exception {
        demoButtons();

        movePointerToPoint(OB_Maths.locationForRect(0.85f, 0.85f, this.bounds()),
                -10, 0.5f, false);
        animateShapeIn(objectDict.get("obj3d"));
        playAudioScene("DEMO", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -10,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -10, 0.5f, true);
        thePointer.hide();

        startScene();
    }

    public void demo1c() throws Exception {
        loadPointer(POINTER_LEFT);

        OBGroup obj2d = (OBGroup) objectDict.get("obj2d");
        animateDrawPath((OBPath) obj2d.objectDict.get("stroke"));

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_RIGHT),
                false,
                this
        );
        playAudioScene("DEMO", 0, true);
        waitForSecs(0.3f);

        OBPath tracePath = (OBPath) objectDict.get("tracepath");
        float x = tracePath.position().x / this.bounds().right;
        float y = tracePath.position().y / this.bounds().bottom;
        movePointerToPoint(OB_Maths.locationForRect(x, y, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);

        animateTracePath(tracePath);
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl obj3d = finger(0,
                    0,
                    Collections.singletonList(objectDict.get("obj3d")),
                    pt);
            if (obj3d != null) {
                OBUtils.runOnOtherThread(() -> {
                    setStatus(STATUS_BUSY);
                    playSfxAudio("tap_2", true);
                    nextScene();
                });
            }
        }
    }

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }

    private void animateDrawPath(OBPath path) {
        lockScreen();
        attachControl(path);
        path.hide();
        path.setStrokeEnd(0.0f);
        path.setPosition(objectDict.get("obj2d").position());
        path.setScale(objectDict.get("obj2d").scale());
        unlockScreen();
        float len = path.length();
        double duration = len * 2 / theMoveSpeed;
        OBAnim anim = OBAnim.propertyAnim("strokeEnd", 1, path);
        path.show();
        OBAnimationGroup.runAnims(Collections.singletonList(anim), duration, true,
                OBAnim.ANIM_EASE_IN_EASE_OUT, this);
    }

    private void animateTracePath(OBPath path) {
        lockScreen();
        attachControl(path);
        path.hide();
        path.setStrokeEnd(0.0f);
        unlockScreen();
        OBAnim anim = new OBAnimBlock() {
            @Override
            public void runAnimBlock(float frac) {
                path.setStrokeEnd(frac);
                thePointer.setPosition(
                        convertPointFromControl(path.sAlongPath(frac, null), path));
            }
        };
        OBAnimationGroup.runAnims(Collections.singletonList(anim), 1f, true,
                OBAnim.ANIM_EASE_IN_EASE_OUT, this);
    }

    private void animateShapeIn(OBControl obj) throws Exception {
        List<OBAnim> anims = new ArrayList<>();
        obj.enable();
        String propertyName = "right";
        float propertyValue = obj.right() - this.bounds().width();
        anims.add(OBAnim.propertyAnim(propertyName, propertyValue, obj));
        playSfxAudio("slide", false);
        OBAnimationGroup.runAnims(anims, 0.7, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitSFX();
    }
}
