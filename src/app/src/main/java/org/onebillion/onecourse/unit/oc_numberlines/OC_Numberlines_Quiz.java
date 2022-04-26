package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.unit.OC_Quiz;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Numberlines_Quiz extends OC_Quiz {

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));
    }

    public void setSceneQ1() {
        loadEvent("Q1");
        for (int i = 1; i <= 5; i++) {
            OBLabel numberLabel = new OBLabel("5", OBUtils.standardTypeFace(),
                    applyGraphicScale(50));
            numberLabel.show();
            numberLabel.setString(String.valueOf(i));
            OBControl rock = filterControls("rock" + i).get(0);
            numberLabel.setPosition(rock.position());
            numberLabel.setZPosition(1f);
            rock.setProperty("label", numberLabel);
            attachControl(numberLabel);
        }
        target = filterControls("rock" + eventAttributes.get("answer")).get(0);
    }

    public void setSceneQ2() {
        loadEvent("Q2");
        PointF numPos = OB_Maths.locationForRect(0.5f, 0.45f, this.bounds());
        objectDict.get("numberline").setPosition(numPos);
        OC_Numberlines_Additions.drawNumberLine(objectDict.get("numberline"),
                11,
                0,
                Color.BLUE,
                Color.MAGENTA,
                Color.BLACK,
                this);
        targets = new ArrayList<>();
        for (String ans : eventAttributes.get("answer").split(",")) {
            targets.add(objectDict.get("num_" + ans));
        }
    }

    public void setSceneQ3() {
        loadEvent("Q3");
        for (int i = 1; i <= 5; i++) {
            OBLabel numberLabel = new OBLabel("5", OBUtils.standardTypeFace(),
                    applyGraphicScale(50));
            numberLabel.show();
            numberLabel.setString(String.valueOf(i));
            OBControl rock = filterControls("rock" + i).get(0);
            numberLabel.setPosition(rock.position());
            numberLabel.setZPosition(1f);
            rock.setProperty("label", numberLabel);
            attachControl(numberLabel);
        }
        target = filterControls("rock" + eventAttributes.get("answer")).get(0);
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        super.touchDownAtPoint(pt, v);
        if (status() == STATUS_AWAITING_CLICK) {
            switch (currentEvent()) {
                case "Q1":
                case "Q3":
                    final OBControl rock = finger(0,
                            0,
                            filterControls("rock.*"),
                            pt);
                    if (rock != null) {
                        OBUtils.runOnOtherThread(() -> onRockClick(rock));
                    }
                    break;
                case "Q2":
                    final OBControl num = finger(0,
                            0,
                            filterControls("num_.*"),
                            pt);
                    if (num != null) {
                        OBUtils.runOnOtherThread(() -> onNumberLineNumberClick(num));
                    }
                    break;
            }
        }
    }

    private void onRockClick(OBControl rock) {
        setAnswerCorrect(target == rock);

        playSFX("click");
        List<OBControl> otherRocks = filterControls("rock.*");
        otherRocks.remove(rock);
        lockScreen();
        for (OBControl otherRock : otherRocks) {
            ((OBLabel) otherRock.propertyValue("label")).setColour(Color.BLACK);
        }
        ((OBLabel) rock.propertyValue("label")).setColour(Color.RED);
        unlockScreen();
    }

    private void onNumberLineNumberClick(OBControl number) {
        setAnswerCorrect(targets.contains(number));

        playSFX("click");
        List<OBControl> otherNumbers = filterControls("num_.*");
        otherNumbers.remove(number);
        lockScreen();
        for (OBControl othernumber : otherNumbers) {
            ((OBLabel) othernumber).setColour(Color.BLACK);
        }
        ((OBLabel) number).setColour(Color.RED);
        unlockScreen();
    }
}
