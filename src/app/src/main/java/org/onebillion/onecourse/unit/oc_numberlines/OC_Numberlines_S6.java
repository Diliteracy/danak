package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.utils.OBUtils;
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
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */

public class OC_Numberlines_S6 extends OC_SectionController {
    OC_CountingRobot robotController;
    PointF robotOriginalPosition;

    OBGroup numberLine;
    OBPath baseLine;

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

        setSceneXX(currentEvent());
    }

    @Override
    public void setSceneXX(String scene) {

    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(this::demo6);
    }

    @Override
    public void doMainXX() throws Exception {
//        startScene();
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
            path.setProperty("number", i);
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

            units.add(new OBGroup(Arrays.asList(path, label)));
        }

        numberLine = new OBGroup(units);
        numberLine.setShouldTexturise(false);
    }
}
