package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.unit.OC_Quiz;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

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
        target = filterControls(
                "rock" + Integer.parseInt(eventAttributes.get("answer"))).get(0);
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        super.touchDownAtPoint(pt, v);
        if (status() == STATUS_AWAITING_CLICK) {
            switch (currentEvent()) {
                case "Q1":
                    final OBControl rock = finger(0,
                            0,
                            filterControls("rock.*"),
                            pt);
                    if (rock != null) {
                        OBUtils.runOnOtherThread(() -> onRockClick(rock));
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
}
