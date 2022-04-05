package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.unit.oc_count100.OC_CountingRobot;
import org.onebillion.onecourse.widget.OBGroup;

import java.util.Arrays;

/**
 * Created by Mohammad Hanifi
 */

public class OC_Numberlines_S6 extends OC_SectionController {
    OC_CountingRobot robotController;
    PointF robotOriginalPosition;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master6");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
        OBGroup robot = (OBGroup) objectDict.get("robot");
        robotController = new OC_CountingRobot(robot, this, new PointF(0.30f,0.75f));
        robotOriginalPosition = OC_Generic.copyPoint(robotController.robot.position());
        robot.setScaleX(-0.38621f);
        robot.setRight(robot.right() + this.bounds().width());
        objectDict.get("robot_arm").setRight(
                objectDict.get("robot_arm").right() + this.bounds().width());
        objectDict.get("robot_pole").setRight(
                objectDict.get("robot_pole").right() + this.bounds().width());
        robotController.setButtonColour(Color.RED);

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
        playSfxAudio("robot_move", false);
        robotController.moveRobotWithObjectsHorizontally(
                Arrays.asList(objectDict.get("robot_arm"), objectDict.get("robot_pole")),
                -this.bounds().width()*1.6f, 5);
        playSFX(null);
        robotController.robot.setScaleX(0.38621f);
        detachControl(objectDict.get("robot_arm"));
        detachControl(objectDict.get("robot_pole"));

        playSfxAudio("robot_move", false);
        robotController.moveRobot(robotOriginalPosition, 5);
        playSFX(null);
        playSfxAudio("wave", false);
        robotController.animateWave();
        waitSFX();
    }
}
