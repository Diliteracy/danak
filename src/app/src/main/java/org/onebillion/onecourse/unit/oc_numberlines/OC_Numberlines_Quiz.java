package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import com.google.common.collect.Iterables;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.unit.OC_Quiz;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.widget.OBPath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Numberlines_Quiz extends OC_Quiz {
    private List<OBControl> selectedObjects = new ArrayList<>();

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

    public void setSceneQ5() {
        loadEvent("Q5");
        for (OBControl box : filterControls("eqbox_.*")) {
            String name = "equation_" + box.attributes().get("id");
            box.show();
            box.setZPosition(0.5f);
            OBPath boxPath = (OBPath) box;
            boxPath.setLineWidth(boxPath.lineWidth() * 2.0f);
            boxPath.sizeToBoundingBoxIncludingStroke();
            boxPath.setLineWidth(boxPath.lineWidth() / 2.0f);
            OC_Numberlines_Additions.loadEquation((String) box.attributes().get("equation"), name,
                    box, Color.BLACK, true, this);
        }
        OC_Numberlines_Additions.drawNumberLine(objectDict.get("numberline"),
                7,
                9,
                Color.BLUE,
                Color.MAGENTA,
                Color.BLACK,
                this);
        for (int i = 9; i < 14; i++) {
            OC_Numberlines_Additions.drawCurveLine(i, true, true, this);
        }
        for (OBControl obj : Iterables.concat(filterControls("linelabel_.*"),
                filterControls("curveline_.*"))) {
            obj.show();
        }

        target = filterControls("equation_eqbox_" + eventAttributes.get("answer")).get(0);
    }

    public void setSceneQ6() {
        loadEvent("Q6");
        for (OBControl box : filterControls("eqbox_.*")) {
            String name = "equation_" + box.attributes().get("id");
            box.show();
            box.setZPosition(0.5f);
            OBPath boxPath = (OBPath) box;
            boxPath.setLineWidth(boxPath.lineWidth() * 2.0f);
            boxPath.sizeToBoundingBoxIncludingStroke();
            boxPath.setLineWidth(boxPath.lineWidth() / 2.0f);
            OC_Numberlines_Additions.loadEquation((String) box.attributes().get("equation"), name,
                    box, Color.BLACK, true, this);
        }
        OC_Numberlines_Additions.drawNumberLine(objectDict.get("numberline"),
                7,
                17,
                Color.BLUE,
                Color.MAGENTA,
                Color.BLACK,
                this);
        for (int i = 23; i > 17; i--) {
            OC_Numberlines_Additions.drawCurveLine(i, false, true, this);
        }
        for (OBControl obj : Iterables.concat(filterControls("linelabel_.*"),
                filterControls("curveline_.*"))) {
            obj.show();
        }

        target = filterControls("equation_eqbox_" + eventAttributes.get("answer")).get(0);
    }

    public void setSceneQ7() {
        loadEvent("Q7");
        PointF numPos = OB_Maths.locationForRect(0.5f, 0.45f, this.bounds());
        objectDict.get("numberline").setPosition(numPos);
        OC_Numberlines_Additions.drawNumberLine(objectDict.get("numberline"),
                11,
                20,
                Color.BLUE,
                Color.MAGENTA,
                Color.BLACK,
                this);
        targets = new ArrayList<>();
        for (String ans : eventAttributes.get("answer").split(",")) {
            targets.add(objectDict.get("num_" + ans));
        }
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
                case "Q7":
                    final OBControl num = finger(0,
                            0,
                            filterControls("num_.*"),
                            pt);
                    if (num != null) {
                        OBUtils.runOnOtherThread(() ->
                                onNumberLineNumberClick(num, currentEvent().equals("Q7")));
                    }
                    break;
                case "Q5":
                case "Q6":
                    final OBControl eqbox = finger(0,
                            0,
                            filterControls("equation_eqbox_.*"),
                            pt);
                    if (eqbox != null) {
                        OBUtils.runOnOtherThread(() -> onEquationBoxClick(eqbox));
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

    private void onNumberLineNumberClick(OBControl number, boolean isMultipleSelectAlowed) {
        playSFX("click");

        if (isMultipleSelectAlowed) {
            ((OBLabel) number).setColour(Color.RED);
            selectedObjects.add(number);
            setAnswerCorrect(targets.equals(selectedObjects));
        } else {
            setAnswerCorrect(targets.contains(number));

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

    private void onEquationBoxClick(OBControl equationBox) {
        setAnswerCorrect(target == equationBox);

        playSFX("click");
        List<OBControl> otherEquationBoxes = filterControls("equation_eqbox_.*");
        otherEquationBoxes.remove(equationBox);
        lockScreen();
        for (OBControl otherEquationBox : otherEquationBoxes) {
            ((OBPath) ((OBGroup) otherEquationBox).objectDict.get("box"))
                    .setStrokeColor(Color.BLACK);
        }
        ((OBPath) ((OBGroup) equationBox).objectDict.get("box"))
                .setStrokeColor(Color.RED);
        unlockScreen();
    }
}
