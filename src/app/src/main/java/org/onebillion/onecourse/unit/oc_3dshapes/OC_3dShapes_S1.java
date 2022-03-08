package org.onebillion.onecourse.unit.oc_3dshapes;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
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
import org.onebillion.onecourse.unit.oc_2dshapes.OC_2dShapes_S1k;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.widget.OBLabel;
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
    List<OBControl> otherObjects = new ArrayList<>();

    Paint drawingPaint;
    Bitmap drawBitmap;
    OBControl obj2d;
    Canvas canvas;
    OBImage drawOn;
    List<PointF> pointQueue = new ArrayList<>();
    long lastTimeDrawn = 0;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("mastera");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        OBUtils.runOnOtherThread(() -> setScene(currentEvent()));

        drawingPaint = new Paint();
        drawingPaint.setStyle(Paint.Style.STROKE);
        drawingPaint.setStrokeWidth(applyGraphicScale(100));
        drawingPaint.setColor(Color.WHITE);
        drawingPaint.setStrokeJoin(Paint.Join.ROUND);
        drawingPaint.setStrokeCap(Paint.Cap.ROUND);
        drawingPaint.setAntiAlias(true);
        drawingPaint.setDither(true);
        drawingPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }

    @Override
    public void setSceneXX(String scene) {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        for (OBControl con : otherObjects) {
            con.hide();
            detachControl(con);
        }
        otherObjects.clear();
        super.setSceneXX(scene);

        setReplayAudio(null);

        OBControl obj3d = objectDict.get("obj3d");
        if (obj3d != null) {
            obj3d.setRight(obj3d.right() + this.bounds().width());
        }

        obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
        }

        setupCanvas();
    }

    public void setScene1c() {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        loadEvent("1c");

        setReplayAudio(null);

        obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
        }

        setupCanvas();
    }

    public void setScene1d() {
        loadEvent("1d");

        setReplayAudio(null);

        objectDict.get("rect2d").hide();
        objectDict.get("rect3d").hide();
    }

    public void setScene1n() {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        for (OBControl con : otherObjects) {
            con.hide();
            detachControl(con);
        }
        otherObjects.clear();
        loadEvent("1n");

        setReplayAudio(null);

        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        if (obj3d != null) {
            obj3d.objectDict.get("obj1").setRight(obj3d.objectDict.get("obj1").right() + this.bounds().width());
        }

        obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
        }

        setupCanvas();
    }

    public void setScene1q() {
        for (Map.Entry<String, OBControl> con : objectDict.entrySet()) {
            con.getValue().hide();
            detachControl(con.getValue());
        }
        objectDict.clear();
        for (OBControl con : otherObjects) {
            con.hide();
            detachControl(con);
        }
        otherObjects.clear();
        loadEvent("1q");

        setReplayAudio(null);

        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        if (obj3d != null) {
            obj3d.objectDict.get("obj1").setRight(obj3d.objectDict.get("obj1").right() + this.bounds().width());
        }

        obj2d = objectDict.get("obj2d");
        if (obj2d != null) {
            obj2d.hide();
        }

        setupCanvas();
    }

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

        startScene(STATUS_AWAITING_CLICK);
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

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        attachControl(drawOn);
        drawOn.show();
        otherObjects.add(drawOn);

        OBControl obj2dColor = obj2d.objectDict.get("fill");
        attachControl(obj2dColor);
        obj2dColor.show();
        otherObjects.add(obj2dColor);

        startScene("COLOUR", STATUS_WAITING_FOR_DRAG);
    }

    public void demo1d() throws Exception {
        loadPointer(POINTER_LEFT);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("DEMO", 0, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()),
                -16, 0.5f, true);
        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);

        OBControl label2dBox = objectDict.get("rect2d");
        OBLabel label2d = OC_Generic.action_createLabelForControl(label2dBox, "دوبعدی",
                0.7f, false, OBUtils.standardTypeFace(), Color.BLACK, this);
        attachControl(label2d);
        label2d.setPosition(label2dBox.position());
        label2dBox.hide();
        otherObjects.add(label2d);
        playSfxAudio("text", true);

        OC_Generic.pointer_moveToObjectByName(
                "rect2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("DEMO", 2, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        playAudioScene("DEMO2", 0, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.7f, 0.65f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("DEMO2", 1, true);
        waitForSecs(0.3f);

        OBControl label3dBox = objectDict.get("rect3d");
        OBLabel label3d = OC_Generic.action_createLabelForControl(label3dBox, "سه‌بعدی",
                0.7f, false, OBUtils.standardTypeFace(), Color.BLACK, this);
        attachControl(label3d);
        label3d.setPosition(label3dBox.position());
        label3dBox.hide();
        otherObjects.add(label3d);
        playSfxAudio("text", true);

        OC_Generic.pointer_moveToObjectByName(
                "rect3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("DEMO2", 2, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
    }

    public void demo1e() throws Exception {
        animateShapeIn(objectDict.get("obj3d"));
        startScene(STATUS_AWAITING_CLICK);
    }

    public void demo1h() throws Exception {
        animateShapeIn(objectDict.get("obj3d"));
        startScene(STATUS_AWAITING_CLICK);
    }

    public void demo1k() throws Exception {
        animateShapeIn(objectDict.get("obj3d"));
        startScene(STATUS_AWAITING_CLICK);
    }

    public void demo1n() throws Exception {
        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        obj3d.objectDict.get("obj1").show();
        animateShapeIn(obj3d.objectDict.get("obj1"));
        waitForSecs(0.2f);
        obj3d.objectDict.get("obj1").hide();
        obj3d.objectDict.get("obj2").show();
        startScene(STATUS_AWAITING_CLICK);
    }

    public void demo1q() throws Exception {
        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        obj3d.objectDict.get("obj1").show();
        animateShapeIn(obj3d.objectDict.get("obj1"));
        waitForSecs(0.2f);
        obj3d.objectDict.get("obj1").hide();
        obj3d.objectDict.get("obj2").show();
        startScene(STATUS_AWAITING_CLICK);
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
                    if (currentEvent().equals("1b")) {
                        nextScene();
                    } else {
                        OBGroup obj2d = (OBGroup) objectDict.get("obj2d");
                        animateDrawPath((OBPath) obj2d.objectDict.get("stroke"));

                        attachControl(drawOn);
                        drawOn.show();
                        otherObjects.add(drawOn);

                        OBControl obj2dColor = obj2d.objectDict.get("fill");
                        attachControl(obj2dColor);
                        obj2dColor.show();
                        otherObjects.add(obj2dColor);

                        startScene("COLOUR", STATUS_WAITING_FOR_DRAG);
                    }
                });
            }
        }

        if (status() == STATUS_AWAITING_CLICK2) {
            ArrayList<OBControl> targets = new ArrayList<>();
            targets.add(objectDict.get("obj3d"));
            targets.add(obj2d);

            OBControl control = null;
            for (OBControl con : targets) {
                if (con.frame.intersects(pt.x, pt.y, pt.x, pt.y)) {
                    control = con;
                }
            }

            if (control != null) {
                OBControl finalControl = control;
                OBUtils.runOnOtherThread(() -> checkTarget(finalControl));
            }
        }

        if (status() == STATUS_WAITING_FOR_DRAG) {
            if (drawOn.frame().contains(pt.x, pt.y)) {
                lastTimeDrawn = SystemClock.uptimeMillis();
                pointQueue.clear();
                pointQueue.add(pt);
                drawPoint(pt);
                setStatus(STATUS_DRAGGING);
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            pointQueue.add(pt);
            long currTime = SystemClock.uptimeMillis();
            if (currTime - lastTimeDrawn > 20) {
                drawPath(pointQueue);
                lastTimeDrawn = currTime;
            }
                /*drawPath(startPoint,pt);
                lastTimeDrawn = SystemClock.uptimeMillis();

                startPoint = pt;*/
            setStatus(STATUS_DRAGGING);
        }
    }

    @Override
    public void touchUpAtPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING) {
            setStatus(STATUS_BUSY);
            if (pointQueue.size() > 0)
                if (pointQueue.size() == 1)
                    drawPoint(pointQueue.get(0));
                else
                    drawPath(pointQueue);
            if (countRemainingPixels() == 0) {
                OBUtils.runOnOtherThread(() -> {
                    try {
                        gotItRightBigTick(true);
                        waitForSecs(0.3f);
                        if (currentEvent().equals("1c")) {
                            nextScene();
                        } else {
                            startScene("D", STATUS_AWAITING_CLICK2);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } else {
                setStatus(STATUS_WAITING_FOR_DRAG);
            }
        }
    }

    @Override
    public void fin() {
        try {
            waitForSecs(0.3f);
            goToCard(OC_3dShapes_S1t.class, (String) params,false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void checkTarget(OBControl control) throws Exception {
        setStatus(STATUS_BUSY);

        boolean isAnswerCorrect = eventAttributes.get("finaltarget").equals(
                control.attributes().get("id").toString());

        if (isAnswerCorrect) {
            control.disable();

            gotItRightBigTick(true);
            waitForSecs(0.3f);

            waitForSecs(0.3f);
            demoFinal();
        } else {
            gotItWrongWithSfx();
            waitSFX();
            setStatus(STATUS_AWAITING_CLICK2);
            playAudioQueuedScene("INCORRECT", 0.3f, false);
        }
    }

    private void setupCanvas() {
        OBControl obj2dColor = ((OBGroup) obj2d).objectDict.get("fill");
        OBControl obj2dStroke = ((OBGroup) obj2d).objectDict.get("stroke");

        OBControl bitmap = obj2dColor.copy();
        drawBitmap = bitmap.drawn();

        drawOn = new OBImage(drawBitmap);
        drawOn.setPosition(obj2d.position());
        drawOn.setZPosition(80f);
        obj2dStroke.setZPosition(90f);
        obj2dColor.setPosition(obj2d.position());
        obj2dColor.setScale(obj2d.scale());

        canvas = new Canvas(drawBitmap);
        canvas.drawBitmap(drawBitmap, obj2dColor.left(), obj2dColor.top(), null);
        Paint p = new Paint();
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        p.setColor(Color.WHITE);
        canvas.drawRect(0, 0, drawBitmap.getWidth(), drawBitmap.getHeight(), p);
    }

    private void refreshObj2dColor() {
        drawOn.setContents(drawBitmap);
        drawOn.setNeedsRetexture();
        drawOn.invalidate();
    }

    private void startScene(int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                this);
    }

    private void startScene(String promptPostfix, int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                promptPostfix,
                this);
    }

    private void demoFinal() throws Exception {
        loadPointer(POINTER_LEFT);

        switch (currentEvent()) {
            case "1e":
                demoFinal1e();
                break;
            case "1h":
                demoFinal1h();
                break;
            case "1k":
                demoFinal1k();
                break;
            case "1n":
                demoFinal1n();
                break;
            case "1q":
                demoFinal1q();
                break;
        }
    }

    private void demoFinal1e() throws Exception {
        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 1, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 2, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 3, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
    }

    private void demoFinal1h() throws Exception {
        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 1, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 2, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
    }

    private void demoFinal1k() throws Exception {
        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 1, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 2, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
    }

    private void demoFinal1n() throws Exception {
        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 1, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        obj3d.objectDict.get("obj2").hide();
        obj3d.objectDict.get("obj1").show();
        movePointerToPoint(OB_Maths.locationForRect(0.8f, 0.68f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("FINAL", 2, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 3, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
    }

    private void demoFinal1q() throws Exception {
        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 0, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj2d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                false,
                this
        );
        playAudioScene("FINAL", 1, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                true,
                this
        );
        OBGroup obj3d = (OBGroup) objectDict.get("obj3d");
        obj3d.objectDict.get("obj2").hide();
        obj3d.objectDict.get("obj1").show();
        movePointerToPoint(OB_Maths.locationForRect(0.64f, 0.5f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("FINAL", 2, true);
        waitForSecs(0.3f);

        OC_Generic.pointer_moveToObjectByName(
                "obj3d",
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_BOTTOM),
                false,
                this
        );
        playAudioScene("FINAL", 3, true);
        waitForSecs(0.3f);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        nextScene();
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
        otherObjects.add(path);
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
        otherObjects.add(path);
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

    private void drawPoint(PointF point) {
        PointF pt1 = this.convertPointToControl(point, drawOn);
        canvas.drawPoint(pt1.x, pt1.y, drawingPaint);
        refreshObj2dColor();
    }

    private void drawPath(List<PointF> points) {
        //MainActivity.log(String.format("drawPath %s",points.size()));
        if (points.size() < 2)
            return;
        if (points.size() == 2) {
            drawPath(points.get(0), points.get(1));
            PointF p = points.get(1);
            points.clear();
            points.add(p);
            refreshObj2dColor();
        } else {
            Path path = new Path();
            PointF p0 = points.get(0);
            PointF pt0 = this.convertPointToControl(p0, drawOn);
            path.moveTo(pt0.x, pt0.y);
            // MainActivity.log(String.format("drawPath moveto %g %g %g %g",p0.x, p0.y,pt0.x,pt0.y));
            for (int i = 1; i < points.size(); i++) {
                PointF p = points.get(i);
                PointF pt1 = this.convertPointToControl(p, drawOn);
                path.lineTo(pt1.x, pt1.y);
                //MainActivity.log(String.format("drawPath lineto %g %g",pt1.x, pt1.y));
            }
            canvas.drawPath(path, drawingPaint);
            PointF pl = points.get(points.size() - 1);
            points.clear();
            points.add(pl);
            refreshObj2dColor();
        }
    }

    private void drawPath(PointF fromPoint, PointF toPoint) {
        PointF pt1 = this.convertPointToControl(fromPoint, drawOn);
        PointF pt2 = this.convertPointToControl(toPoint, drawOn);

        canvas.drawLine(pt1.x, pt1.y, pt2.x, pt2.y, drawingPaint);
        //MainActivity.log(String.format("drawPath %g %g %g %g",pt1.x, pt1.y, pt2.x, pt2.y));

        refreshObj2dColor();
    }

    private int countRemainingPixels() {
        int w = drawBitmap.getWidth();
        int h = drawBitmap.getHeight();
        int tot = 0;
        int[] pixels = new int[w];
        for(int i = 0;i < h;i++)
        {
            drawBitmap.getPixels(pixels, 0, w, 0, i, w, 1);
            for(int j = 0;j < w;j++)
            {
                int px = pixels[j];
                if(px != Color.TRANSPARENT)
                {
                    tot++;
                }
            }
        }
        return tot;
    }
}
