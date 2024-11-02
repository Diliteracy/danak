package org.onebillion.onecourse.unit.oc_diagnostics;


import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kLetterCase;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kLowercase;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kTotalAvailableOptions;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kTotalQuestions;
import static org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsManager.kUppercase;

import android.graphics.Color;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBLabel;
import org.onebillion.xml.OBXMLManager;
import org.onebillion.xml.OBXMLNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

public class OC_Diagnostics_TouchCorrectLetter extends OC_Diagnostics_TouchCorrectObject
{


    public void doAudio(String scene) throws Exception
    {
        if (questions == null) return;
        //
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        String letterName = (String) currentQuestion.correctAnswers.get(0);
        String phonemeAudio = String.format("is_%s", letterName.toLowerCase());
        //
        List replayAudio = new ArrayList();
        replayAudio.addAll(getAudioForScene(scene, "PROMPT"));
        replayAudio.add(phonemeAudio);
        setReplayAudio(replayAudio);
        //
        OBLogger.log("Correct answer is [%s]", letterName);
        //
        promptAudioLock = playAudioQueued(replayAudio, false);
    }


    public void buildScene()
    {
        if (questions == null) return;
        //
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        Map exerciseData = OC_DiagnosticsManager.getInstance().parametersForEvent(eventUUID);
        String letterCase = (String) exerciseData.get(kLetterCase);
        for (int i = 0; i < currentQuestion.distractors.size(); i++)
        {
            OBControl labelBox = objectDict.get(String.format("label%s", i + 1));
            String letterName = currentQuestion.distractors.get(i);
            if (letterCase.equals(kUppercase))
            {
                letterName = OC_Generic.toTitleCase(letterName);
            }
            else if (letterName.equals(kLowercase))
            {
                letterName = letterName.toLowerCase();
            }
            OBLabel letterLabel = OC_Generic.action_createLabelForControl(labelBox, letterName, 1.0f, false, AssetUtils.INSTANCE.getStandardTypeFace(), Color.BLACK, this);
            letterLabel.setProperty("letter", letterName);
            //
            touchables.add(letterLabel);
            //
            attachControl(letterLabel);
            detachControl(labelBox);
        }
        deleteControls("label.*");
    }


    public static void convertAllToLowerCase(List<String> strings)
    {
        ListIterator<String> iterator = strings.listIterator();
        while (iterator.hasNext())
        {
            iterator.set(iterator.next().toLowerCase());
        }
    }

    public boolean isAnswerCorrect(OBControl label, boolean saveInformation)
    {
        OC_DiagnosticsQuestion currentQuestion = questions.get(currNo);
        //
        List correctAnswers = new ArrayList();
        correctAnswers.addAll(currentQuestion.correctAnswers);
        convertAllToLowerCase(correctAnswers);
        //
        String userAnswer = ((String) label.propertyValue("letter")).toLowerCase();
        //
        if (saveInformation)
        {
            relevantParametersForRemedialUnits = new ArrayList();
            relevantParametersForRemedialUnits.addAll(correctAnswers);
            relevantParametersForRemedialUnits.add(userAnswer);
        }
        return correctAnswers.contains(userAnswer);
    }


    public List<OC_DiagnosticsQuestion> generateQuestionsForExercise(String eventUUID) throws Exception
    {
        List result = new ArrayList<>();
        Map exerciseData = OC_DiagnosticsManager.getInstance().parametersForEvent(eventUUID);
        Map<String, Object> availableParameters = OC_DiagnosticsManager.getInstance().unitsPerParameterForEvent(eventUUID);
        //
        List allParameters = new ArrayList();
        for (String parameter : availableParameters.keySet()) {
            allParameters.add(parameter.substring(parameter.lastIndexOf("is_") + 3));
        }
        //
        int totalQuestions = Integer.parseInt((String) exerciseData.get(kTotalQuestions));
        int possibleAnswerCount = Math.min(
                allParameters.size(),
                Integer.parseInt((String) exerciseData.get(kTotalAvailableOptions))
        );
        String letterCase = (String) exerciseData.get(kLetterCase);
        //
        OBXMLManager xmlManager = new OBXMLManager();
        OBXMLNode letterExclusionsXML = xmlManager.parseFile(AssetUtils.INSTANCE.getInputStreamForPath(getLocalPath("_letter_exclusions.xml"))).get(0);
        List<List<String>> letterExclusions = new ArrayList<>();
        for (OBXMLNode node : letterExclusionsXML.children)
        {
            List<String> exclusionList = Arrays.asList(node.contents.split(","));
            letterExclusions.add(exclusionList);
        }
        //
        for (int i = 0; i < totalQuestions; i++)
        {
            List<String> randomParameters = OBUtils.randomlySortedArray(allParameters);
            List selectedParameters = new ArrayList<>();
            for (String letterName : randomParameters)
            {
                if (letterCase.equalsIgnoreCase(kLowercase))
                {
                    letterName = letterName.toLowerCase();
                }
                if (letterCase.equalsIgnoreCase(kUppercase))
                {
                    letterName = OC_Generic.toTitleCase(letterName);
                }
                //
                boolean exclusionTriggered = false;
                for (List<String> exclusionList : letterExclusions)
                {
                    // mohammad: when we put single letter as exclusion we want to exclude that letter
                    // from the question regardless of other letters.
                    if (exclusionList.size() == 1 && exclusionList.contains(letterName)) {
                        exclusionTriggered = true;
                        break;
                    }

                    for (String letter : exclusionList)
                    {
                        if (selectedParameters.contains(letter) && exclusionList.contains(letterName))
                        {
                            exclusionTriggered = true;
                            break;
                        }
                    }
                    if (exclusionTriggered)
                    {
                        break;
                    }
                }
                if (exclusionTriggered)
                {
                    continue;
                }
                if (selectedParameters.contains(letterName)) continue;
                //
                selectedParameters.add(letterName);
                if (selectedParameters.size() == possibleAnswerCount)
                {
                    break;
                }
            }
            //
            List unitsUsed = new ArrayList<>();
            String correctAnswer = (String) OBUtils.randomlySortedArray(selectedParameters).get(0);
            List distractors = OBUtils.randomlySortedArray(selectedParameters);
            List uniqueUnits = new ArrayList(new HashSet(unitsUsed));
            OC_DiagnosticsQuestion question = new OC_DiagnosticsQuestion(eventUUID,Arrays.asList(correctAnswer), distractors, uniqueUnits);
            result.add(question);
        }
        return result;
    }

}







