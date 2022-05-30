package org.onebillion.onecourse.unit;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;

/**
 * Created by Mohammad Hanifi
 */
public class OC_Quiz extends OC_SectionController {
    private boolean isAnswerCorrect = false;
    private int correctAnswersCount = 0;
    private int currentQuestionNumber = 1;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        eventsDict.putAll(loadXML(getConfigPath("quiz.xml")));
        loadFingers();
        loadEvent("master_quiz");

        String question = parameters.get("question");
        if (question != null) {
            currentQuestionNumber = Integer.parseInt(question);
        }

        String correctAnswers = parameters.get("totalCorrectAnswers");
        if (correctAnswers != null) {
            correctAnswersCount = Integer.parseInt(correctAnswers);
        }

        eventIndex = currentQuestionNumber - 1;

        for (int i = currentQuestionNumber + 1; i <= 10; i++) {
            objectDict.get("progress_" + i).setColourOverlay(Color.GRAY);
        }

        if (currentQuestionNumber == 11) {

        }

        OBUtils.runOnOtherThread(() -> setScene("Q" + currentQuestionNumber));
    }

    @Override
    public void doMainXX() throws Exception {
        disableConfirmButton();
        startScene();
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            final OBControl confirmButton = finger(0,
                    0,
                    filterControls("confirm"),
                    pt);
            if (confirmButton != null && confirmButton.isEnabled()) {
                OBUtils.runOnOtherThread(() -> onConfirmClick(confirmButton));
            }
        }
    }

    public void setAnswerCorrect(boolean answerCorrect) {
        isAnswerCorrect = answerCorrect;
    }

    public void enableConfirmButton() {
        objectDict.get("confirm").enable();
        objectDict.get("confirm").lowlight();
    }

    public void disableConfirmButton() {
        objectDict.get("confirm").disable();
        objectDict.get("confirm").setHighlightColour(
                Color.argb(180, 200, 200, 200));
    }

    private void onConfirmClick(OBControl confirmButton) throws Exception {
        setStatus(STATUS_BUSY);
        confirmButton.highlight();

        waitForSecs(0.5f);
        confirmButton.lowlight();

        if (isAnswerCorrect) {
            correctAnswersCount++;
            gotItRightBigTick(true);
        } else {
            gotItWrongBigCross();
        }
        nextQuestion();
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

    private void startScene() throws Exception {
        OBMisc.doSceneAudio(4,
                currentEvent(),
                setStatus(STATUS_AWAITING_CLICK),
                this);
    }
}
