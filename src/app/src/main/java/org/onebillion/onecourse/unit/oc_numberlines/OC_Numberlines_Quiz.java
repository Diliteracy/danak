package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.util.MutableBoolean;
import android.view.View;

import com.google.common.collect.Iterables;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.core.utils.ScrollingHelper;
import org.onebillion.onecourse.unit.OC_Quiz;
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
public class OC_Numberlines_Quiz extends OC_Quiz {
    private List<OBControl> selectedObjects = new ArrayList<>();

    private OBGroup moveableNumberLine;
    private OBPath baseLine;
    private float limitLeft, limitRight;
    private PointF snapLoc;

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

    public void setSceneQ4() {
        loadEvent("Q4");

        OBControl box = objectDict.get("eqbox");
        String name = "equation_" + box.attributes().get("id");
        box.setZPosition(0.5f);
        box.setAnchorPoint(0.5f, 0.5f);
        box.setScale(1.6f);
        OC_Numberlines_Additions.loadEquation((String) box.attributes().get("equation"), name,
                box, Color.BLUE, true, this);
        box.hide();

        OC_Numberlines_Additions.drawNumberLine(objectDict.get("numberline"),
                9,
                4,
                Color.BLUE,
                Color.MAGENTA,
                Color.BLACK,
                this);

        targetNo = Integer.parseInt(eventAttributes.get("answer"));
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

    public void setSceneQ8() {
        loadEvent("Q8");
        limitLeft = objectDict.get("centrebox").position().x - 18f;
        limitRight = objectDict.get("centrebox").position().x;
        snapLoc = OB_Maths.locationForRect(0.5f,
                0.5f,
                objectDict.get("centrebox").getWorldFrame());

        PointF tempBaseLineStartPoint = new PointF(0, 165f);
        PointF tempBaseLineEndPoint = new PointF(this.bounds().width(), 165f);
        baseLine = new OBPath(tempBaseLineStartPoint, tempBaseLineEndPoint);
        baseLine.setLineWidth(applyGraphicScale(7));
        baseLine.setStrokeColor(Color.BLUE);
        baseLine.setZPosition(4);
        baseLine.sizeToBoundingBoxIncludingStroke();
        baseLine.setStrokeEnd(1f);
        attachControl(baseLine);
        baseLine.show();

        objectDict.get("centrebox").setZPosition(-1);
        createNumberLine();
        attachControl(moveableNumberLine);

        targetNo = Integer.parseInt(eventAttributes.get("answer"));
    }

    public void setSceneQ9() {
        loadEvent("Q9");
        limitLeft = objectDict.get("centrebox").position().x - 18f;
        limitRight = objectDict.get("centrebox").position().x;
        snapLoc = OB_Maths.locationForRect(0.5f,
                0.5f,
                objectDict.get("centrebox").getWorldFrame());

        PointF tempBaseLineStartPoint = new PointF(0, 165f);
        PointF tempBaseLineEndPoint = new PointF(this.bounds().width(), 165f);
        baseLine = new OBPath(tempBaseLineStartPoint, tempBaseLineEndPoint);
        baseLine.setLineWidth(applyGraphicScale(7));
        baseLine.setStrokeColor(Color.BLUE);
        baseLine.setZPosition(4);
        baseLine.sizeToBoundingBoxIncludingStroke();
        baseLine.setStrokeEnd(1f);
        attachControl(baseLine);
        baseLine.show();

        objectDict.get("centrebox").setZPosition(-1);
        createNumberLine();
        attachControl(moveableNumberLine);

        targetNo = Integer.parseInt(eventAttributes.get("answer"));
    }

    public void setSceneQ10() {
        loadEvent("Q10");
        OBControl image = objectDict.get("image");
        List<List<Float>> arrs = Arrays.asList(
                OBMisc.stringToFloatList(eventAttributes.get("loc1"), ","),
                OBMisc.stringToFloatList(eventAttributes.get("loc2"), ","));
        int index = 1;
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < arrs.get(i).size(); j += 2) {
                OBControl screenImage = image.copy();
                screenImage.setPosition(
                        OB_Maths.locationForRect(arrs.get(i).get(j), arrs.get(i).get(j + 1),
                                objectDict.get(
                                        String.format("container%s", i + 1)).getWorldFrame()));
                attachControl(screenImage);
                screenImage.show();
                screenImage.setZPosition(2);
                objectDict.put(String.format("obj%s", index), screenImage);
                index++;
            }
        }

        target = filterControls("container" + eventAttributes.get("answer")).get(0);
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
                case "Q4":
                    final OBControl number = finger(0,
                            0,
                            filterControls("num_.*"),
                            pt);
                    if (number != null) {
                        OBUtils.runOnOtherThread(() ->
                                onEquationNumberLineNumberClick(number));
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
                case "Q8":
                case "Q9":
                    final OBControl line = finger(-1, -1,
                            Collections.singletonList(moveableNumberLine), pt);
                    if (line != null) {
                        setStatus(STATUS_BUSY);
                        OBUtils.runOnOtherThread(() -> {
                            OBGroup group = (OBGroup) line;
                            dragOffset = OB_Maths.DiffPoints(group.position(), pt);
                            moveableNumberLine = group;
                            moveableNumberLine.setProperty("touch_loc", pt);
                            if (moveableNumberLine.isEnabled()) {
                                ScrollingHelper.prepareForScrollMeasureTickValue(moveableNumberLine,
                                        0.0025f,
                                        0.99f,
                                        applyGraphicScale(0.08f),
                                        applyGraphicScale(0.08f));
                            }
                            long time = setStatus(STATUS_DRAGGING);
                            moveableNumberLine.setProperty("time", time);
                        });
                    }
                    break;
                case "Q10":
                    final OBControl tree = finger(0,
                            0,
                            filterControls("container.*"),
                            pt);
                    if (tree != null) {
                        OBUtils.runOnOtherThread(() -> onTreeClick(tree));
                    }
                    break;
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING && moveableNumberLine != null && moveableNumberLine.isEnabled()) {
            float x = OB_Maths.AddPoints(pt, dragOffset).x;
            setNumberLinePosition(moveableNumberLine, x);
            ScrollingHelper.measureScrollSpeed(moveableNumberLine);
        }
    }

    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING && moveableNumberLine != null) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!moveableNumberLine.isEnabled())
                    return;
                moveableNumberLine.setProperty("time", time);
                MutableBoolean finished = new MutableBoolean(false);
                while (!this._aborting && !finished.value && time == (long) moveableNumberLine.propertyValue(
                        "time")) {
                    if (time == (long) moveableNumberLine.propertyValue("time")) {
                        PointF pos = ScrollingHelper.nextScrollingLocation(moveableNumberLine,
                                finished);
                        if (!setNumberLinePosition(moveableNumberLine, pos.x))
                            finished.value = true;
                    }
                    waitForSecs(0.001f);
                }
                if (!this._aborting)
                    snapClosest(time, moveableNumberLine, false);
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
        setAnswerCorrect(targetNo == (Integer) unit.propertyValue("number"));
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
        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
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
        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
    }

    private void onEquationNumberLineNumberClick(OBControl number) throws Exception {
        objectDict.get("confirm").disable();
        objectDict.get("confirm").setHighlightColour(
                Color.argb(180, 200, 200, 200));
        OC_Numberlines_Additions.resetNumberLine(false, false, this);
        for (int i = 12 ; i > (int) number.propertyValue("num_value") ; i--) {
            OC_Numberlines_Additions.animateCurve(i,
                    false,
                    0.3f,
                    false,
                    true,
                    this);
        }
        setAnswerCorrect((int) number.propertyValue("num_value") == targetNo);

        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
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
        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
        unlockScreen();
    }

    private void onTreeClick(OBControl tree) {
        setAnswerCorrect(target == tree);

        playSFX("click");
        List<OBControl> otherTrees = filterControls("container.*");
        otherTrees.remove(tree);
        lockScreen();
        for (OBControl otherTree : otherTrees) {
            otherTree.lowlight();
        }
        tree.highlight();
        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
        unlockScreen();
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

        moveableNumberLine = new OBGroup(units);
        moveableNumberLine.setShouldTexturise(false);
        // numberline must have a background for better scrolling. color doesn't matter.
        moveableNumberLine.setBackgroundColor(Color.RED);
    }
}
