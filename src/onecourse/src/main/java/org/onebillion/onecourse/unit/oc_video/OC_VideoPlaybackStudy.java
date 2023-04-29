package org.onebillion.onecourse.unit.oc_video;

import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.controller.OBSectionController;
import org.onebillion.onecourse.OC_SectionController;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBPresenter;
import org.onebillion.widget.OBVideoPlayer;

import java.util.List;
import java.util.Map;

/**
 * Created by alan on 30/08/2017.
 */

public class OC_VideoPlaybackStudy extends OC_SectionController
{
    OBPresenter presenter;
    OBGroup presenter_group;
    OBControl video;
    OBVideoPlayer videoPlayer;
    boolean presenterIsTalking;
    float delayAfterVideoStops;

    public void prepare()
    {
        //
        setStatus(0);
        //
        presenterIsTalking = false;
        //
        theMoveSpeed = bounds().width();
        initialised = true;
        processParams();
        String eventsFileName = String.format("%s.xml",sectionName());
        String eventsFilePath = getConfigPath(eventsFileName);
        eventsDict = loadXML(eventsFilePath);
        //
        String audioFileName = String.format("%saudio.xml",sectionName());
        String audioFilePath = getConfigPath(audioFileName);
        loadAudioXML(audioFilePath);
        //
        loadFingers();
        loadEvent("master");
        //masterObjects = objectDict.copy();
        doVisual(currentEvent());
        setUpPlayer();
        //
        String delay = parameters.get("delay");
        if (delay == null)
        {
            delayAfterVideoStops = 1.0f;
        }
        else
        {
            delayAfterVideoStops = Float.parseFloat(delay);
        }
    }

    public void start()
    {
        setStatus(0);
        OBUtils.runOnOtherThread(new OBUtils.RunLambda() {
            @Override
            public void run() throws Exception {
                if (!performSel("demo",currentEvent()))
                {
                    doBody(currentEvent());
                }
                action_startScene();
            }});
    }

    void setUpPlayer()
    {
        String videoFile = parameters.get("video");
        String videoFilePath = OBVideoPlayer.getVideoPath(videoFile);
        videoPlayer = new OBVideoPlayer(video.frame(),this,false,true);
        videoPlayer.setZPosition(video.zPosition()+1);
//        joker: original value was OBVideoPlayer.VP_FILL_TYPE_ASPECT_FILL
        videoPlayer.setFillType(OBVideoPlayer.VP_FILL_TYPE_ASPECT_FIT);    //
        attachControl(videoPlayer);
        videoPlayer.prepareForPlaying(AssetUtils.INSTANCE.getAssetFileDescriptorForPath(videoFilePath),0,null);
        videoPlayer.playAfterPrepare = false;
        videoPlayer.stopOnCompletion = true;
    }

    public void action_startScene() throws Exception
    {
        //
        String presenterIntro = parameters.get("presenterIntro");
        boolean usesPresenter = presenterIntro != null;
        //
        Map<String, List> eventd = (Map<String, List>) getAudioScene(presenterIntro);
        if(eventd == null)
        {
            usesPresenter = false;
        }
        //
        if(usesPresenter)
        {

            List introAudio = eventd.get("DEMO");
            List endAudio = eventd.get("DEMO2");
            //
            if(introAudio == null || introAudio.size()  == 0)
            {
                usesPresenter = false;
            }
            if(endAudio == null || endAudio.size()  == 0)
            {
                usesPresenter = false;
            }
        }
        if(usesPresenter)
        {
            presenterIsTalking = true;
            //
            List introAudio = eventd.get("DEMO");
            final List endAudio = eventd.get("DEMO2");
            //
            waitForSecs(0.3f);
            //
            presenter_show();
            waitForSecs(0.3f);
            //
            presenter.speak(introAudio,this);
            waitForSecs(0.3f);
            //
            presenter_hide();
            waitForSecs(0.3f);
            //
            presenterIsTalking = false;
            final OBSectionController fthis = this;
            //
            videoPlayer.start(new OBUtils.RunLambda()
            {
                public void run() throws Exception
                {
                    presenterIsTalking = true;
                    //
                    presenter_show();
                    waitForSecs(0.3f);
                    //
                    presenter.speak(endAudio,fthis);
                    //
                    waitForSecs(0.3f);
                    //
                    presenter_hide();
                    waitForSecs(0.3f);
                    //
                    presenterIsTalking = false;
                    //
                    waitForSecs(delayAfterVideoStops);
                    //
                    nextScene();
                }
            });
        }
        else
        {
            videoPlayer.start(new OBUtils.RunLambda()
            {
                @Override
                public void run() throws Exception
                {
                    waitForSecs(delayAfterVideoStops);
                    //
                    nextScene();
                }
            });
        }
    }

    public void cleanUp()
    {
        super.cleanUp();
        //
        videoPlayer.stop();
        videoPlayer.cleanUp(OBMainViewController.getInstance().getRenderer());
    }

    public void setSceneXX(String scene)
    {
        //
        action_prepareScene(false);
        //
    }


    public void  action_prepareScene(boolean redrawScene)
    {
        presenter_group =(OBGroup ) objectDict.get("presenter");
        //
        presenter_group.hide();
        presenter_group.hideMembers("faceside");
        //
        presenter = OBPresenter.characterWithGroup((OBGroup) presenter_group.objectDict.get("faceforward"));
        presenter_group.objectDict.get("faceforward").show();
        //
        presenter.showOnly("mouth_0");
        //
        video = objectDict.get("video");
        video.setHeight(video.height() + 60f);
        video.setBottom(video.bottom() + 50f);
    }

    public void  presenter_show()
    {
        presenter_group.show();
        playSFX("snap");
    }

    public void  presenter_hide()
    {
        presenter_group.hide();
        playSFX("suction_plop");
    }

    public void  onPause()
    {
        if(videoPlayer != null)
        {
            videoPlayer.pause();
        }
    }


    public void  onResume()
    {
        if(videoPlayer != null && !presenterIsTalking)
        {
            videoPlayer.start();
        }
    }


}
