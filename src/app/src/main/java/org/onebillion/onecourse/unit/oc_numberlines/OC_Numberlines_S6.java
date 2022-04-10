package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.MutableBoolean;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.core.utils.ScrollingHelper;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.oc_count100.OC_CountingRobot;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.widget.OBPath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

/**
 * Created by Mohammad Hanifi
 */

public class OC_Numberlines_S6 extends OC_SectionController {
    private OC_CountingRobot robotController;
    private OBControl robotButton;
    private PointF robotOriginalPosition;

    private OBGroup numberLine;
    private OBPath baseLine;

    private float limitLeft, limitRight;
    private PointF snapLoc;

    private List<Integer> targetNumbers = new ArrayList<>();
    private List<Integer> highlightNumbers = new ArrayList<>();
    private int currentNumber;

    private boolean isInTimerMode;
    private OBLabel correctAnswersCountTimerMode;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master6");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        OBGroup robot = (OBGroup) objectDict.get("robot");
        robotController = new OC_CountingRobot(robot, this, new PointF(0.30f, 0.75f));
        robotOriginalPosition = OC_Generic.copyPoint(robotController.robot.position());
        robot.setScaleX(-0.38621f);
        robot.setRight(robot.right() + this.bounds().width());
        objectDict.get("robot_arm").setRight(
                objectDict.get("robot_arm").right() + this.bounds().width());
        objectDict.get("robot_pole").setRight(
                objectDict.get("robot_pole").right() + this.bounds().width());
        robotController.setButtonColour(Color.RED);

        objectDict.get("centrebox").hide();

        limitLeft = objectDict.get("centrebox").position().x - 18f;
        limitRight = objectDict.get("centrebox").position().x;
        snapLoc = OB_Maths.locationForRect(0.5f,
                0.5f,
                objectDict.get("centrebox").getWorldFrame());

        robotButton = robotController.robot.objectDict.get("buttoncolour");

        correctAnswersCountTimerMode = new OBLabel(
                "33",
                OBUtils.standardTypeFace(),
                applyGraphicScale(60));
        correctAnswersCountTimerMode.setPosition(objectDict.get("score_circle").position());
        correctAnswersCountTimerMode.setColour(Color.RED);
        correctAnswersCountTimerMode.setZPosition(2f);
        correctAnswersCountTimerMode.hide();
        correctAnswersCountTimerMode.setString("0");
        attachControl(correctAnswersCountTimerMode);

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {
        super.setSceneXX(scene);
        targetNumbers.clear();
        if (eventAttributes.get("num") != null) {
            String[] nums = eventAttributes.get("num").split(",");
            for (String target : nums) {
                targetNumbers.add(Integer.valueOf(target));
            }
        }
        highlightNumbers.clear();
        if (eventAttributes.get("hilite") != null) {
            String[] nums = eventAttributes.get("hilite").split(",");
            for (String target : nums) {
                highlightNumbers.add(Integer.valueOf(target));
            }
        }
        if (eventAttributes.get("timemode") != null) {
            isInTimerMode = Boolean.valueOf(eventAttributes.get("timemode"));
        }
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6);
    }

    @Override
    public void doMainXX() throws Exception {
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6g() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(0.68f, 0.56f, this.bounds()),
                -16, 0.5f, true);
        waitAudio();

        robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.58f, 0.40f, this.bounds()),
                objectDict.get("centrebox").position()
        );

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        highlightLabels(7);
        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);
        lowlightLabels(7);

        dragOffset = null;
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6l() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(0.20f, 0.56f, this.bounds()),
                -16, 0.5f, true);
        waitAudio();

        robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.20f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.85f, 0.40f, this.bounds())
        );

        demoDragNumberLine(
                OB_Maths.locationForRect(0.23f, 0.40f, this.bounds()),
                objectDict.get("centrebox").position()
        );

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        highlightLabels(20);
        playAudioScene("DEMO", 1, true);
        waitForSecs(0.3f);
        lowlightLabels(20);

        dragOffset = null;
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6q() throws Exception {
        loadPointer(POINTER_LEFT);

        robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.23f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.85f, 0.40f, this.bounds())
        );

        demoDragNumberLine(
                OB_Maths.locationForRect(0.23f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.85f, 0.40f, this.bounds())
        );

        demoDragNumberLine(
                OB_Maths.locationForRect(0.23f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.85f, 0.40f, this.bounds())
        );

        demoDragNumberLine(
                OB_Maths.locationForRect(0.23f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.70f, 0.40f, this.bounds())
        );

        playAudioScene("DEMO", 0, false);
        OC_Generic.pointer_moveToObject(
                objectDict.get("centrebox"),
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        highlightLabels(5);
        waitAudio();

        playAudioScene("DEMO", 1, false);
        OC_Generic.pointer_moveToObject(
                findNumberLineUnitLabel(5),
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        highlightLabels(7);
        waitAudio();

        playAudioScene("DEMO", 2, false);
        OC_Generic.pointer_moveToObject(
                findNumberLineUnitLabel(7),
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        waitAudio();

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        playAudioScene("DEMO", 3, true);
        waitForSecs(0.3f);
        lowlightLabels(5, 7);

        dragOffset = null;
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6v() throws Exception {
        loadPointer(POINTER_LEFT);

        playAudioScene("DEMO", 0, false);
        movePointerToPoint(OB_Maths.locationForRect(0.68f, 0.56f, this.bounds()),
                -16, 0.5f, true);
        waitAudio();

        robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.68f, 0.40f, this.bounds()),
                objectDict.get("centrebox").position()
        );

        OC_Generic.pointer_moveToObject(
                objectDict.get("centrebox"),
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        playAudioScene("DEMO", 1, true);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        dragOffset = null;
        startScene(STATUS_WAITING_FOR_DRAG);
    }

    public void demo6y() throws Exception {
        loadPointer(POINTER_LEFT);

        OBAnimationGroup.runAnims(
                Collections.singletonList(OBAnim.propertyAnim("left",
                        objectDict.get("centrebox").position().x - 20f,
                        numberLine)),
                0.3,
                true,
                OBAnim.ANIM_EASE_IN_EASE_OUT,
                this);

        playAudioScene("DEMO", 0, true);

        playSfxAudio("pop", false);
        lockScreen();
        objectDict.get("score_circle").show();
        objectDict.get("timer_bg").show();
        objectDict.get("timer_fg").show();
        correctAnswersCountTimerMode.show();
        unlockScreen();
        waitSFX();

        OC_Generic.pointer_moveToObject(
                objectDict.get("timer_fg"),
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_BOTTOM, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        playAudioScene("DEMO", 1, true);

        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        dragOffset = null;
        startScene(STATUS_AWAITING_CLICK);
    }

    @Override
    public void touchDownAtPoint(final PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            final OBControl line = finger(-1, -1, Collections.singletonList(numberLine), pt);
            if (line != null) {
                setStatus(STATUS_BUSY);
                OBUtils.runOnOtherThread(() -> {
                    OBGroup group = (OBGroup) line;
                    dragOffset = OB_Maths.DiffPoints(group.position(), pt);
                    numberLine = group;
                    numberLine.setProperty("touch_loc", pt);
                    if (numberLine.isEnabled()) {
                        ScrollingHelper.prepareForScrollMeasureTickValue(numberLine,
                                0.0025f,
                                0.99f,
                                applyGraphicScale(0.08f),
                                applyGraphicScale(0.08f));
                    }
                    long time = setStatus(STATUS_DRAGGING);
                    numberLine.setProperty("time", time);
                    robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);
                });
            } else {
                final OBControl control = finger(0,
                        0,
                        Collections.singletonList(robotButton),
                        pt);
                if (control != null && control.isEnabled()) {
                    OBUtils.runOnOtherThread(() -> {
                        robotButton.disable();
                        setStatus(STATUS_CHECKING);
                        if (targetNumbers.contains(currentNumber)) {
                            robotController.setButtonColour(Color.GREEN);
                            robotController.setFaceExpression(OC_CountingRobot.ROBOT_HAPPY);

                            targetNumbers.remove((Integer) currentNumber);
                            if (targetNumbers.size() > 0) {
                                gotItRightBigTick(false);
                                robotButton.enable();
                                setStatus(STATUS_WAITING_FOR_DRAG);
                            } else {
                                if (isInTimerMode) {
                                    correctAnswersCountTimerMode.setString(String.valueOf(
                                            Integer.parseInt(
                                                    correctAnswersCountTimerMode.text()) + 1));
                                    gotItRightBigTick(false);
                                    robotButton.enable();
                                    demoTimerMode();
                                } else {
                                    gotItRightBigTick(true);
                                    robotButton.enable();
                                    if (!highlightNumbers.isEmpty()) {
                                        highlightLabels(highlightNumbers);
                                        playAudioQueuedScene("FINAL", true);
                                        lowlightLabels(highlightNumbers);
                                    }
                                    nextScene();
                                }
                            }
                            robotController.animateFrontButtonColour(Color.RED, 0.2f);
                        } else {
                            gotItWrongWithSfx();
                            robotButton.enable();
                            setStatus(STATUS_WAITING_FOR_DRAG);
                            playAudioQueuedScene("INCORRECT", 0.3f, false);
                        }
                    });
                }
            }
        } else if (status() == STATUS_AWAITING_CLICK) {
            final OBControl control = finger(0,
                    0,
                    Collections.singletonList(objectDict.get("timer_bg")),
                    pt);
            if (control != null) {
                OBUtils.runOnOtherThread(() -> playSfxAudio("timer", true));
                startTimer();
                OBUtils.runOnOtherThread(this::demoTimerMode);
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING && numberLine != null && numberLine.isEnabled()) {
            float x = OB_Maths.AddPoints(pt, dragOffset).x;
            setNumberLinePosition(numberLine, x);
            ScrollingHelper.measureScrollSpeed(numberLine);
            robotController.eyesTrackPoint(pt,false);
        }
    }

    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING && numberLine != null) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                long time = setStatus(STATUS_WAITING_FOR_DRAG);
                if (!numberLine.isEnabled())
                    return;
                numberLine.setProperty("time", time);
                MutableBoolean finished = new MutableBoolean(false);
                while (!this._aborting && !finished.value && time == (long) numberLine.propertyValue(
                        "time")) {
                    if (time == (long) numberLine.propertyValue("time")) {
                        PointF pos = ScrollingHelper.nextScrollingLocation(numberLine, finished);
                        if (!setNumberLinePosition(numberLine, pos.x))
                            finished.value = true;
                    }
                    waitForSecs(0.001f);
                }
                if (!this._aborting)
                    snapClosest(time, numberLine, false);
            });
        }
    }

    private boolean setNumberLinePosition(OBGroup line, float x) {
        PointF pos = OBMisc.copyPoint(line.position());
        float width = line.width() * 0.5f;
        if (x + width <= limitRight) {
            pos.x = limitRight - width;
            lockScreen();
            line.setPosition(pos);
            unlockScreen();
            return false;
        } else if (x - width >= limitLeft) {
            pos.x = limitLeft + width;
            lockScreen();
            line.setPosition(pos);
            unlockScreen();
            return false;
        } else {
            pos.x = x;
            lockScreen();
            line.setPosition(pos);
            unlockScreen();
            return true;
        }
    }

    private void snapClosest(long time, OBGroup line, boolean instant) throws Exception {
        if (line.left() >= limitLeft || line.right() < limitRight)
            return;

        OBControl unit = OBMisc.nearestControlToPoint(line.members,
                convertPointToControl(snapLoc, line));
        if (unit == null) {
            return;
        }
        float dist = OB_Maths.locationForRect(0.5f, 0.5f, unit.getWorldFrame()).x - snapLoc.x;
        if (instant) {
            lockScreen();
            line.setPosition(line.position().x - dist, line.position().y);
            unlockScreen();
        } else {
            float width = unit.width() * 0.5f;
            PointF startPos = OBMisc.copyPoint(line.position());
            float frac = 0;
            long starttime = System.currentTimeMillis();
            float duration = 0.20f * Math.abs(dist) / width;
            if (duration <= 0)
                return;
            else if (duration < 0.05f)
                duration = 0.05f;

            while (time == (long) line.propertyValue("time") && frac < 1) {
                frac = (System.currentTimeMillis() - starttime) / (duration * 1000);
                frac = OB_Maths.easein(frac);
                lockScreen();
                line.setPosition(startPos.x - dist * frac, line.position().y);
                unlockScreen();
                waitForSecs(0.005f);
            }
        }
        currentNumber = (Integer) unit.propertyValue("number");
    }

    private void demo6() throws Exception {
        PointF tempBaseLineStartPoint = new PointF(objectDict.get("robot_pole").position().x,
                objectDict.get("robot_pole").top());
        PointF tempBaseLineEndPoint = new PointF(
                objectDict.get("robot_pole").position().x - this.bounds().width() * 1.6f,
                objectDict.get("robot_pole").top());
        baseLine = new OBPath(tempBaseLineStartPoint, tempBaseLineEndPoint);
        baseLine.setLineWidth(applyGraphicScale(7));
        baseLine.setStrokeColor(Color.BLUE);
        baseLine.setZPosition(4);
        baseLine.sizeToBoundingBoxIncludingStroke();
        baseLine.setStrokeEnd(0.0f);
        attachControl(baseLine);
        OBAnim anim = OBAnim.propertyAnim("strokeEnd", 1, baseLine);
        baseLine.show();

        lockScreen();
        objectDict.get("centrebox").setZPosition(-1);
        createNumberLine();
        numberLine.setRight(numberLine.right() + this.bounds().width() * 1.6f);
        attachControl(numberLine);
        unlockScreen();

        playSfxAudio("robot_move", false);
        robotController.moveRobotWithObjectsHorizontally(
                Arrays.asList(objectDict.get("robot_arm"), objectDict.get("robot_pole"),
                        numberLine),
                -this.bounds().width() * 1.6f, 5, Collections.singletonList(anim));
        playSFX(null);
        robotController.robot.setScaleX(0.38621f);

        lockScreen();
        detachControl(objectDict.get("robot_arm"));
        detachControl(objectDict.get("robot_pole"));
        unlockScreen();

        playSfxAudio("robot_move", false);
        robotController.moveRobot(robotOriginalPosition, 5);
        playSFX(null);
        playSfxAudio("wave", false);
        robotController.animateWave();
        waitSFX();

        playSfxAudio("pop", false);
        objectDict.get("centrebox").show();
        waitSFX();

        loadPointer(POINTER_LEFT);
        OC_Generic.pointer_moveToObject(
                robotController.robot,
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_TOP, OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        playAudioScene("DEMO", 0, true);

        movePointerToPoint(OB_Maths.locationForRect(0.87f, 0.5f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("DEMO", 1, true);
        playAudioScene("DEMO", 2, true);

        robotController.setFaceExpression(OC_CountingRobot.ROBOT_NEUTRAL);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.87f, 0.40f, this.bounds()),
                objectDict.get("centrebox").position()
        );

        movePointerToPoint(OB_Maths.locationForRect(0.7f, 0.5f, this.bounds()),
                -16, 0.5f, true);
        playAudioScene("DEMO", 3, true);

        playAudioScene("DEMO", 4, true);

        demoDragNumberLine(
                OB_Maths.locationForRect(0.85f, 0.40f, this.bounds()),
                OB_Maths.locationForRect(0.40f, 0.40f, this.bounds())
        );

        movePointerToPoint(OB_Maths.locationForRect(0.60f, 0.84f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("DEMO", 5, true);

        OC_Generic.pointer_moveToObject(
                robotButton,
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE),
                true,
                this
        );
        robotController.setFaceExpression(OC_CountingRobot.ROBOT_HAPPY);
        robotController.setButtonColour(Color.GREEN);
        playSfxAudio("robot_button", true);

        movePointerToPoint(OB_Maths.locationForRect(0.95f, 0.5f, this.bounds()),
                -16, 0.5f, false);
        playAudioScene("DEMO", 6, true);
        playAudioScene("DEMO", 7, true);

        OC_Generic.pointer_moveToObject(
                robotController.robot,
                -16,
                0.3f,
                EnumSet.of(OC_Generic.Anchor.ANCHOR_MIDDLE, OC_Generic.Anchor.ANCHOR_RIGHT),
                true,
                this
        );
        playAudioScene("DEMO", 8, true);

        robotController.animateFrontButtonColour(Color.RED, 0.2f);
        robotButton.enable();
        movePointerToPoint(OB_Maths.locationForRect(0.5f, 1.1f, this.bounds()),
                -16, 0.5f, true);
        thePointer.hide();

        dragOffset = null;
        setStatus(STATUS_WAITING_FOR_DRAG);
    }

    private void demoTimerMode() {
        Random rand = new Random();
        int randomNumber = rand.nextInt(101);
        targetNumbers.clear();
        targetNumbers.add(randomNumber);
        playAudio("n_" + randomNumber);
        setReplayAudio(Collections.singletonList("n_" + randomNumber));
        setStatus(STATUS_WAITING_FOR_DRAG);
    }

    private void createNumberLine() {
        List<OBControl> units = new ArrayList<>();

        for (int i = 0; i <= 100; i++) {
            OBPath path = new OBPath(
                    new PointF(objectDict.get("centrebox").position().x, baseLine.top()),
                    new PointF(objectDict.get("centrebox").position().x, baseLine.top() + 80f));
            path.setLineWidth(applyGraphicScale(7));
            path.setStrokeColor(Color.MAGENTA);
            path.setZPosition(3);
            path.sizeToBoundingBoxIncludingStroke();
            path.setAnchorPoint(new PointF(0.5f, 1));
            path.setLeft(i * 120f + path.left());

            OBLabel label = new OBLabel(
                    String.valueOf(i),
                    OBUtils.standardTypeFace(),
                    applyGraphicScale(60));
            label.setPosition(path.position());
            label.setTop(label.top() + path.height() + 2f);
            label.setColour(Color.BLACK);

            OBGroup unit = new OBGroup(Arrays.asList(path, label));
            unit.setProperty("number", i);
            unit.objectDict.put("label", label);
            units.add(unit);
        }

        numberLine = new OBGroup(units);
        numberLine.setShouldTexturise(false);
        // numberline must have a background for better scrolling. color doesn't matter.
        numberLine.setBackgroundColor(Color.RED);
    }

    private void startScene(int status) throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(status),
                this);
    }

    private void highlightLabels(Integer... highlightNumbers) {
        highlightLabels(Arrays.asList(highlightNumbers));
    }

    private void highlightLabels(List<Integer> highlightNumbers) {
        for (int number : highlightNumbers) {
            OBLabel label = findNumberLineUnitLabel(number);
            if (label != null) {
                label.setColour(Color.RED);
            }
        }
    }

    private void lowlightLabels(Integer... lowlightNumbers) {
        lowlightLabels(Arrays.asList(lowlightNumbers));
    }

    private void lowlightLabels(List<Integer> lowlightNumbers) {
        for (int number : lowlightNumbers) {
            OBLabel label = findNumberLineUnitLabel(number);
            if (label != null) {
                label.setColour(Color.BLACK);
            }
        }
    }

    private OBLabel findNumberLineUnitLabel(int number) {
        for (OBGroup unit : (List<OBGroup>) (Object) numberLine.members) {
            if ((Integer) unit.propertyValue("number") == number) {
                return ((OBLabel) unit.objectDict.get("label"));
            }
        }
        return null;
    }

    private void demoDragNumberLine(PointF from, PointF to) throws Exception {
        OBAnim dragAnimation = new OBAnimBlock() {
            @Override
            public void runAnimBlock(float frac) {
                robotController.eyesTrackPoint(thePointer.position(),false);
                float x = OB_Maths.AddPoints(thePointer.position(), dragOffset).x;
                setNumberLinePosition(numberLine, x);
                ScrollingHelper.measureScrollSpeed(numberLine);
            }
        };

        movePointerToPoint(from, -16, 0.5f, true);
        playSfxAudio("drag", false);
        dragOffset = OB_Maths.DiffPoints(numberLine.position(), from);
        movePointerToPoint(to, -16, 0.6f, false);
        OBAnimationGroup.runAnims(Collections.singletonList(dragAnimation),
                0.6f,
                true,
                OBAnim.ANIM_EASE_IN_EASE_OUT,
                this);
        snapClosest(System.nanoTime(), numberLine, true);
        waitSFX();
    }

    private void startTimer() {
        objectDict.get("timer_bar").setScaleX(0);
        objectDict.get("timer_bar").setLeft(objectDict.get("timer_bg").left());
        objectDict.get("timer_bar").show();

        long totalTimeInMilli = 120000;
        new CountDownTimer(totalTimeInMilli, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                float percentage = (totalTimeInMilli - millisUntilFinished) * 100f /
                        totalTimeInMilli * 0.01f;
                objectDict.get("timer_bar").setScaleX(percentage);
                objectDict.get("timer_bar").setLeft(objectDict.get("timer_bg").left());
            }

            @Override
            public void onFinish() {
                    OBUtils.runOnOtherThread(() -> {
                        playSfxAudio("alarm", false);
                        long endTime = System.currentTimeMillis() + 1000;
                        while (System.currentTimeMillis() < endTime) {
                            OBAnimationGroup.runAnims(
                                    Collections.singletonList(
                                            OBAnim.opacityAnim(0f, objectDict.get("timer_bar"))),
                                    0.2f,
                                    true,
                                    OBAnim.ANIM_EASE_IN_EASE_OUT,
                                    OC_Numberlines_S6.this);
                            OBAnimationGroup.runAnims(
                                    Collections.singletonList(
                                            OBAnim.opacityAnim(1f, objectDict.get("timer_bar"))),
                                    0.1f,
                                    true,
                                    OBAnim.ANIM_EASE_IN_EASE_OUT,
                                    OC_Numberlines_S6.this);
                        }
                        waitSFX();
                        gotItRightBigTick(true);
                        playAudioScene("FINAL", 0, true);
                        loadPointer(POINTER_LEFT);
                        OC_Generic.pointer_moveToObject(
                                objectDict.get("score_circle"),
                                -16,
                                0.3f,
                                EnumSet.of(OC_Generic.Anchor.ANCHOR_LEFT,
                                        OC_Generic.Anchor.ANCHOR_MIDDLE),
                                true,
                                OC_Numberlines_S6.this
                        );
                        playAudioScene("FINAL", 1, true);
                        movePointerToPoint(
                                OB_Maths.locationForRect(0.5f, 1.1f,
                                        OC_Numberlines_S6.this.bounds()),
                                -16, 0.5f, true);
                        thePointer.hide();

                        robotController.setButtonColour(Color.GREEN);
                        robotController.moveRobot(
                                new PointF(OC_Numberlines_S6.this.bounds().width() + 100f,
                                        robotController.robot.position().y), 1f);

                        nextScene();
                    });
            }
        }.start();
    }
}
