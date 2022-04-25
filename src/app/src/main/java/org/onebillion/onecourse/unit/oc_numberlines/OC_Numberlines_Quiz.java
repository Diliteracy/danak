package org.onebillion.onecourse.unit.oc_numberlines;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Numberlines_Quiz extends OC_SectionController {
    private boolean isAnswerCorrect = false;
    private int correctAnswersCount = 0;
    private int currentQuestionNumber = 1;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master1");
        events = Arrays.asList(eventAttributes.get("scenes").split(","));

        String question = parameters.get("question");
        if (question != null) {
            currentQuestionNumber = Integer.parseInt(question);
        }

        String correctAnswers = parameters.get("totalCorrectAnswers");
        if (correctAnswers != null) {
            correctAnswersCount = Integer.parseInt(correctAnswers);
        }

        eventIndex = currentQuestionNumber - 1;

        for (int i = currentQuestionNumber + 1 ; i <= 10 ; i++) {
            objectDict.get("progress_" + i).setColourOverlay(Color.GRAY);
        }

        if (currentQuestionNumber == 11) {

        }

        OBUtils.runOnOtherThread(() -> setScene("Q" + currentQuestionNumber));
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
    public void doMainXX() throws Exception {
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl confirmButton = finger(0,
                    0,
                    filterControls("confirm"),
                    pt);
            if (confirmButton != null) {
                OBUtils.runOnOtherThread(() -> onConfirmClick(confirmButton));
            } else {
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
    }

    private void onConfirmClick(OBControl confirmButton) throws Exception {
        setStatus(STATUS_BUSY);
        confirmButton.highlight();

        if (isAnswerCorrect) {
            correctAnswersCount++;
        }
        gotItRightBigTick(true);
        nextQuestion();
    }

    private void onRockClick(OBControl rock) {
        isAnswerCorrect = target == rock;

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

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }

    private void nextQuestion() {
        String params = "eventq";
        String presenterName = parameters.get("presenterName");
        if (presenterName != null && !presenterName.isEmpty())
            params += "/presenterName=" + presenterName;
        params += String.format("/question=%s/totalCorrectAnswers=%s",
                currentQuestionNumber + 1,
                correctAnswersCount);
        String finalParams = params;
        OBUtils.runOnMainThread(
                () -> MainViewController().pushViewController(this.getClass(),
                        true,
                        true,
                        finalParams,
                        true));
    }
}
