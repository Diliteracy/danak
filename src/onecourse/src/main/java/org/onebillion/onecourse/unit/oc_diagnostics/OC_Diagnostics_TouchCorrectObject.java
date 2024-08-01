package org.onebillion.onecourse.unit.oc_diagnostics;

import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kParameterMaxWordLength;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kTotalAvailableOptions;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kTotalQuestions;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBLabel;
import org.onebillion.word.OBPhoneme;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Created by pedroloureiro on 03/05/2018.
 */


public class OC_Diagnostics_TouchCorrectObject extends OC_Diagnostics
{

    public void prepare()
    {
        super.prepare();
        doVisual(currentEvent());
    }


    public List<OC_DiagnosticsQuestion> generateQuestionsForExercise(String eventUUID) throws Exception
    {
        List result = new ArrayList<>();
        Map exerciseData = OC_DiagnosticsManager.getInstance().parametersForEvent(eventUUID);
        Map<String, List> availableParameters = OC_DiagnosticsManager.getInstance().unitsPerParameterForEvent(eventUUID);
        List allParameters = Arrays.asList(availableParameters.keySet().toArray());
        //
        int totalQuestions = Integer.parseInt((String) exerciseData.get(kTotalQuestions));
        int possibleAnswerCount = Integer.parseInt((String) exerciseData.get(kTotalAvailableOptions));
        //
        String maxLengthString = (String) exerciseData.get(kParameterMaxWordLength);
        int maxLength = 0;
        if (maxLengthString != null)
        {
            maxLength = Integer.parseInt(maxLengthString);
        }
        //
        if (allParameters.size() < possibleAnswerCount)
        {
            OBLogger.log("OC_Diagnostics_TouchCorrectObject:generateQuestionsForExercise --> ERROR: not enough parameters to run this exercise [%s]", eventUUID);
            return null;
        }
        List pickedAnswers = new ArrayList<>();
        for (int i = 0; i < totalQuestions; i++)
        {
            List<String> randomParameters = OBUtils.randomlySortedArray(allParameters);
            List<String> selectedParameters = new ArrayList<>();
            for (String phonemeUUID : randomParameters)
            {
                OBPhoneme phoneme = (OBPhoneme) OC_DiagnosticsManager.getInstance().WordComponents().get(phonemeUUID);
                int length = phoneme.text.length();
                int occurrences_m = length - phoneme.text.replace("m", "").length();
                int occurrences_w = length - phoneme.text.replace("w", "").length();
                //
                length += occurrences_m + occurrences_w;
                //
                if (maxLength > 0 && length > maxLength)
                {
                    continue;
                }
                selectedParameters.add(phonemeUUID);
                if (selectedParameters.size() == possibleAnswerCount)
                {
                    break;
                }
            }
            List unitsUsed = new ArrayList<>();
            for (String parameter : selectedParameters)
            {
                unitsUsed.addAll(availableParameters.get(parameter));
            }
            String correctAnswer;
            do
            {
                correctAnswer = OBUtils.randomlySortedArray(selectedParameters).get(0);
            }
            while (pickedAnswers.contains(correctAnswer));
            //
            pickedAnswers.add(correctAnswer);
            //
            List distractors = OBUtils.randomlySortedArray(selectedParameters);
            List uniqueUnits = new ArrayList(new HashSet(unitsUsed));
            //
            OC_DiagnosticsQuestion question = new OC_DiagnosticsQuestion(eventUUID, Arrays.asList(correctAnswer), distractors, uniqueUnits);
            result.add(question);
        }
        return result;
    }


    public void doAudio(String scene) throws Exception
    {
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        OBPhoneme phoneme = (OBPhoneme) OC_DiagnosticsManager.getInstance().WordComponents().get(currentQuestion.correctAnswers.get(0));
        //
        List replayAudio = new ArrayList();
        replayAudio.addAll(getAudioForScene(scene, "PROMPT"));
        replayAudio.add(phoneme.audio());
        //
        setReplayAudio(replayAudio);
        OBLogger.log("Correct answer is [%s]", phoneme.text);
        playAudioQueuedScene("PROMPT", 0.3f, true);
        //
        phoneme.playAudio(this, false);
    }


    public void buildScene()
    {
        if (questions == null) return;
        //
        int totalParameters = filterControls("label.*").size();
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        float fontSize = bestFontSize();
        //
        OBLogger.log("OC_Diagnostics_TouchCorrectObject --> using font size %f.()", fontSize);
        for (int i = 0; i < totalParameters; i++)
        {
            OBControl labelBox = objectDict.get(String.format("label%s", i + 1));
            String phonemeUUID = currentQuestion.distractors.get(i);
            OBPhoneme phoneme = (OBPhoneme) OC_DiagnosticsManager.getInstance().WordComponents().get(phonemeUUID);
            if (phoneme == null)
            {
                OBLogger.log("OC_Diagnostics_TouchCorrectObject --> ERROR: unable to find phoneme with UUID [%s]", phonemeUUID);
                return;
            }
            OBLabel phonemeLabel = OC_Generic.action_createLabelForControl(labelBox, phoneme.text, 1.0f, false, false, AssetUtils.INSTANCE.getStandardTypeFace(), fontSize, Color.BLACK, this);
            phonemeLabel.setFontSize(fontSize);
            phonemeLabel.sizeToBoundingBox();
            phonemeLabel.setProperty("phoneme", phoneme);
            touchables.add(phonemeLabel);
            attachControl(phonemeLabel);
            detachControl(labelBox);
        }
    }


    public float bestFontSize()
    {
        float fontSize = -1;
        OBControl labelBox = objectDict.get("label1");
        for (OC_DiagnosticsQuestion question : questions)
        {
            for (String distractor : question.distractors)
            {
                OBPhoneme phoneme = (OBPhoneme) OC_DiagnosticsManager.getInstance().WordComponents().get(distractor);
                OBLabel phonemeLabel = OC_Generic.action_createLabelForControl(labelBox, phoneme.text, 1.0f, false, AssetUtils.INSTANCE.getStandardTypeFace(), Color.BLACK, this);
                fontSize = (fontSize == -1 || fontSize > phonemeLabel.fontSize()) ? phonemeLabel.fontSize() : fontSize;
                detachControl(phonemeLabel);
            }
        }
        return fontSize;
    }


    public void toggleTouchedObject(OBControl control, boolean value)
    {
        OBLabel label = (OBLabel) control;
        label.setColour(value ? Color.RED : Color.BLACK);
    }


    public boolean isAnswerCorrect(OBControl label, boolean saveInformation)
    {
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        OBPhoneme userAnswer = (OBPhoneme) label.propertyValue("phoneme");
        //
        if (saveInformation)
        {
            relevantParametersForRemedialUnits = new ArrayList();
            relevantParametersForRemedialUnits.addAll(currentQuestion.correctAnswers);
            relevantParametersForRemedialUnits.add(userAnswer.soundid);
        }
        return currentQuestion.correctAnswers.contains(userAnswer.soundid);
    }


    public void showAnswerFeedback(OBControl userAnswer) throws Exception
    {
        boolean answerCorrect = isAnswerCorrect(userAnswer, false);
        //
        lockScreen();
        if (answerCorrect)
        {
            loadTickAtControl(userAnswer);
        }
        else
        {
            loadCrossAtControl(userAnswer);
        }
        unlockScreen();
        //
        waitForSecs(1.2f);
    }


    public void checkObject(OBControl control) throws Exception
    {
        setStatus(STATUS_CHECKING);
        toggleTouchedObject(control, true);
        if (isAnswerCorrect(control, true))
        {
            gotItRightBigTick(false);
            waitForSecs(0.3f);
            //
            toggleTouchedObject(control, false);
            showAnswerFeedback(control);
            OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
            currentQuestion.result = "CORRECT";
            OC_DiagnosticsManager.getInstance().addToQuestions(currentQuestion);
            currNo++;
            if (currNo >= questions.size())
            {
                OC_DiagnosticsManager.getInstance().markQuestion(eventUUID, true, Arrays.asList());
                return;
            }
            else
            {
                lockScreen();
                endScene();
                buildScene();
                unlockScreen();
                //
                doAudio(currentEvent());
            }
        }
        else
        {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            toggleTouchedObject(control, false);
            showAnswerFeedback(control);
            OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
            currentQuestion.result = "WRONG";
            OC_DiagnosticsManager.getInstance().addToQuestions(currentQuestion);
            OC_DiagnosticsManager.getInstance().markQuestion(eventUUID, false, relevantParametersForRemedialUnits);
            return;
        }
        setStatus(STATUS_AWAITING_CLICK);
    }


    public Object findObject(PointF pt)
    {
        OBControl c = finger(0, 2, touchables, pt, true);
        return c;
    }


    public void checkConfirmAnswerButton(OBControl control) throws Exception
    {
        setStatus(STATUS_CHECKING);
        if (isAnswerCorrect(control, true))
        {
            gotItRightBigTick(false);
            waitForSecs(0.3f);
            //
            showAnswerFeedback(control);
            waitForSecs(0.6f);
            //
            OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
            currentQuestion.result = "CORRECT";
            OC_DiagnosticsManager.getInstance().addToQuestions(currentQuestion);
            currNo++;
            if (currNo >= questions.size())
            {
                OC_DiagnosticsManager.getInstance().markQuestion(eventUUID, true, Arrays.asList());
            }
            else
            {
                lockScreen();
                endScene();
                buildScene();
                unlockScreen();
                //
                doAudio(currentEvent());
            }
        }
        else
        {
            gotItWrongWithSfx();
            waitForSecs(0.3f);
            //
            showAnswerFeedback(control);
            waitForSecs(0.6f);
            //
            OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
            currentQuestion.result = "WRONG";
            OC_DiagnosticsManager.getInstance().addToQuestions(currentQuestion);
            OC_DiagnosticsManager.getInstance().markQuestion(eventUUID, false, relevantParametersForRemedialUnits);
        }
        setStatus(STATUS_AWAITING_CLICK);
    }



    public Object findConfirmAnswerButton(PointF pt)
    {
        OBControl c = finger(0,2,Arrays.asList(confirmAnswerButton),pt, true);
        return c;

    }
    public void touchDownAtPoint(PointF pt, View v)
    {
        if (status() == STATUS_AWAITING_CLICK)
        {
            updateLastActionTimeStamp(true);
            final Object obj = findObject(pt);
            if (obj != null)
            {
                OBUtils.runOnOtherThread(new OBUtils.RunLambda()
                {
                    public void run() throws Exception
                    {
                        checkObject((OBControl) obj);
                    }
                });
            }
            else
            {
                final Object button = findConfirmAnswerButton(pt);
                if (button != null)
                {
                    OBUtils.runOnOtherThread(new OBUtils.RunLambda()
                    {
                        public void run() throws Exception
                        {
                            checkConfirmAnswerButton((OBControl) button);

                        }
                    });
                }
            }
        }
    }
}
