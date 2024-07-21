package org.onebillion.onecourse.unit.oc_diagnostics;

import android.graphics.PointF;
import android.os.Bundle;
import android.os.Parcelable;

import org.onebillion.controller.OBMainViewController;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBPresenter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Created by pedroloureiro on 03/05/2018.
 */


public class OC_DiagnosticsIntro extends OC_Diagnostics
{
    OBPresenter presenter;
    boolean endSequence;
    List fixedEvents;


    public void prepare()
    {
        OC_DiagnosticsManager.getInstance().prepare();
        super.prepare();
        String endValue = parameters.get("end");
        endSequence = endValue != null && endValue.equals("true");
        if (parameters.get("events") != null)
        {
            fixedEvents = Arrays.asList(parameters.get("events").split(","));
        }
        String debugValue = parameters.get("debug");
        boolean debugFlag = (debugValue != null) && debugValue.equals("true");
        if (!endSequence)
        {
            int totalQuestions = 10;
            String totalQuestionsParameter = parameters.get("questions");
            if (totalQuestionsParameter != null) totalQuestions = Integer.parseInt(totalQuestionsParameter);

            //
            OC_DiagnosticsManager.getInstance().resetDiagnostics(totalQuestions, (String) params, fixedEvents, debugFlag);
        }
        OBGroup presenterControl = (OBGroup) objectDict.get("presenter");
        if (presenterControl != null)
        {
            presenter = OBPresenter.characterWithGroup((OBGroup) objectDict.get("presenter"));
            presenter.control.setZPosition(200);
            presenter.control.setProperty("restpos", OC_Generic.copyPoint(presenter.control.position()));
            presenter.control.setRight(0);
            presenter.control.show();
        }
        //
        hideControls("background.*");
        events = new ArrayList<>();
        if (endSequence)
        {
            events.add("exit");
        }
        else
        {
            events.add("intro");
        }
        doVisual(currentEvent());
    }


    public void setSceneXX(String scene)
    {
        OBLogger.log("Intro Scene %s", scene);
        showQuestionProgress(!endSequence);
    }

    public void finishEvent()
    {
        try {
            waitForSecs(0.3);
            playAudioQueuedScene("finale", "DEMO", true);

            Bundle additionalData = new Bundle();
            additionalData.putInt("totalQuestionsCount",
                    OC_DiagnosticsManager.getInstance().getTotalQuestionsCount());
            additionalData.putInt("wrongAnswersCount",
                    OC_DiagnosticsManager.getInstance().getWrongAnswersCount());
            additionalData.putParcelableArrayList("questions",
                    (ArrayList<? extends Parcelable>) OC_DiagnosticsManager.getInstance().getQuestions());
            List<String> remedialUnits = OC_DiagnosticsManager.getInstance().getRemedialUnits();
            if (!remedialUnits.isEmpty()) {
                additionalData.putStringArrayList("remedialUnits", new ArrayList<>(remedialUnits));
            }
            OBMainViewController.getInstance().sectionFin(this, additionalData);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void start()
    {
        setStatus(STATUS_BUSY);
        if (fixedEvents != null)
        {
            if (endSequence)
            {
                OBUtils.runOnOtherThread(() -> {
                    OBLogger.log("OC_DiagnosticsIntro --> fixed events detected --> exit event");
                    finishEvent();
                });
            }
            else
            {
                OBLogger.log("OC_DiagnosticsIntro --> fixed events detected --> loading first question");
                OC_DiagnosticsManager.getInstance().loadCurrentQuestion();
            }
        }
        else
        {
            OBUtils.runOnOtherThread(new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    try
                    {
                        if (!performSel("demo", currentEvent()))
                        {
                            doBody(currentEvent());
                        }
                    }
                    catch (Exception e)
                    {
                        OBLogger.log("OC_DiagnosticsIntro --> Exception caught %s", e.toString());
                        e.printStackTrace();
                    }
                }
            });
        }
    }


    public void demointro() throws Exception
    {
        setStatus(STATUS_BUSY);
        presenter.walk((PointF) presenter.control.settings.get("restpos"));
        presenter.faceFront();
        waitForSecs(0.2f);
        //
        List audioFiles = getAudioForScene(currentEvent(), "DEMO");
        presenter.speak(audioFiles, 0.3f, this);
        PointF currPos = OC_Generic.copyPoint(presenter.control.position());
        OBControl front = presenter.control.objectDict.get("front");
        PointF destPos = new PointF(bounds().width() + 2.5f * front.width(), currPos.y);
        presenter.walk(destPos);
        //
        OC_DiagnosticsManager.getInstance().loadCurrentQuestion();
    }


    public void demoexit() throws Exception
    {
        setStatus(STATUS_BUSY);
        int wrongAnswers = OC_DiagnosticsManager.getInstance().WrongAnswers();
        String audioScene = wrongAnswers == 0 ? "DEMO" : wrongAnswers == 1 ? "DEMO2" : wrongAnswers == 2 ? "DEMO3" : "DEMO4";
        List audioFiles = getAudioForScene(currentEvent(), audioScene);
        //
        presenter.walk((PointF) presenter.control.settings.get("restpos"));
        presenter.faceFront();
        waitForSecs(0.2f);
        //
        presenter.speak(audioFiles, 0.3f, this);
        PointF currPos = OC_Generic.copyPoint(presenter.control.position());
        OBControl front = presenter.control.objectDict.get("front");
        PointF destPos = new PointF(0 - 2.5f * front.width(), currPos.y);
        presenter.walk(destPos);
        finishEvent();
    }




}






