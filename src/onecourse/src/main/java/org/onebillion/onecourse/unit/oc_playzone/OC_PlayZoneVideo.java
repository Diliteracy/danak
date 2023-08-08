package org.onebillion.onecourse.unit.oc_playzone;

import static org.danakapp.danak.core.cache.PlayZoneMediaManager.MEDIA_VIDEO;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.PointF;
import android.graphics.RectF;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;

import org.danakapp.danak.core.asset.AssetUtils;
import org.danakapp.danak.core.cache.PreferencesManager;
import org.onebillion.animation.OBAnim;
import org.onebillion.animation.OBAnimationGroup;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.controller.OBSectionController;
import org.onebillion.media.OBCameraManager;
import org.onebillion.media.OBVideoRecorder;
import org.onebillion.onecourse.OC_SectionController;
import org.onebillion.utils.OBUtils;
import org.onebillion.utils.OB_Maths;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBPath;
import org.onebillion.widget.OBVideoPlayer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Created by michal on 13/04/2017.
 */

public class OC_PlayZoneVideo extends OC_SectionController {
    OBVideoPlayer videoPlayer;
    OBCameraManager cameraManager;
    OBVideoRecorder videoRecorder;

    boolean videoOrientationFront;
    OBControl screenOverlay;
    OBGroup progressBar;
    boolean recording;
    String currentFileName, videoFilePath, thumbnailFilePath, videoFileName, thumbnalFileName;

    static int VIDEO_DURATION = 10;

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master");
        screenOverlay = objectDict.get("video_overlay");
        screenOverlay.setFrame(new RectF(bounds()));
        progressBar = (OBGroup) objectDict.get("camera_progress");
        OBPath bar = (OBPath) progressBar.objectDict.get("progress");
        bar.setStrokeEnd(0);
        OBControl screenView = objectDict.get("video_frame");
        screenView.setFrame(new RectF(bounds()));
        videoOrientationFront = false;
        @SuppressLint("SimpleDateFormat") String fileName = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss").format(new Date());
        currentFileName = String.format("video_%s", fileName);
        List<String> files = PlayZoneMediaUtils.mediasNamesForNewFile(MEDIA_VIDEO);
        thumbnalFileName = files.get(0);
        videoFileName = files.get(1);
        thumbnailFilePath = AssetUtils.INSTANCE.getPathToMedia(thumbnalFileName);
        videoFilePath = AssetUtils.INSTANCE.getPathToMedia(videoFileName);

        videoPlayer = new OBVideoPlayer(screenView.frame(), this, true, false);
        videoRecorder = new OBVideoRecorder(videoFilePath, this);
        cameraManager = new OBCameraManager(this);
        videoPlayer.setZPosition(screenView.zPosition());
        attachControl(videoPlayer);
        videoOrientationFront = true;
        // TODO: disabled toggle video orientation temporarily because of a bug which makes it unusable.
        //  it should be fixed as soon as possible.
        objectDict.get("camera_icon").hide();
        detachControl(objectDict.get("camera_icon"));
    }

    public int buttonFlags() {
        return OBMainViewController.SHOW_TOP_LEFT_BUTTON;

    }

    public void setSceneXX(String scene) {
        super.setSceneXX(scene);

    }

    public void doMainXX() {

    }

    @Override
    public void cleanUp() {
        try {
            cameraManager.onPause();
            videoRecorder.onPause();
            videoPlayer.cleanUp(OBMainViewController.getInstance().getRenderer());
            AssetUtils.INSTANCE.deleteEmptyFilesInPlayZoneVideoDirectory();
        } catch (Exception e) {
            e.printStackTrace();
        }

        super.cleanUp();
    }


    @Override
    public void start() {
        OBUtils.runOnOtherThread(() -> {

            cameraManager.startPreviewForRecording(videoPlayer, videoRecorder, videoOrientationFront ? OBCameraManager.CAMERA_FRONT : OBCameraManager.CAMERA_BACK);
            setStatus(STATUS_AWAITING_CLICK);
        });

    }


    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            // TODO: disabled toggle video orientation temporarily because of a bug which makes it unusable.
            //  it should be fixed as soon as possible.
            /*if (finger(0, 2, Arrays.asList(objectDict.get("camera_icon")), pt) != null) {
                setStatus(STATUS_BUSY);
                OBUtils.runOnOtherThread(() -> {
                    toggleVideoOrientation();
                    setStatus(STATUS_AWAITING_CLICK);
                });

            } else */

            if (finger(0, 2, Arrays.asList(objectDict.get("recording_button")), pt) != null) {
                setStatus(STATUS_BUSY);
                final OBGroup button = (OBGroup) objectDict.get("recording_button");
                button.objectDict.get("highlight").show();
                recording = true;
                OBUtils.runOnOtherThread(() -> {
                    playSFX("click");
                    waitForSecs(0.2f);
                    lockScreen();
                    button.hide();
                    objectDict.get("camera_icon").hide();
                    OBMainViewController.getInstance().topLeftButton.hide();
                    progressBar.show();
                    screenOverlay.hide();
                    unlockScreen();
                    OBPath bar = (OBPath) progressBar.objectDict.get("progress");
                    videoRecorder.startMediaRecorderAndTimer(-1);
                    OBAnimationGroup.runAnims(Arrays.asList(OBAnim.propertyAnim("strokeEnd", 1, bar)), VIDEO_DURATION, true, OBAnim.ANIM_LINEAR, null);
                    //animateRecordingPulse();

                    finishRecording();
                   /* OBUtils.runOnOtherThreadDelayed(VIDEO_DURATION, new OBUtils.RunLambda()
                    {
                        public void run() throws Exception
                        {
                            finishRecording();
                        }

                    });*/
                });
            }
        }
    }


    public void toggleVideoOrientation() throws Exception {
        videoOrientationFront = !videoOrientationFront;
        cameraManager.stopWithWait();
        videoPlayer.clearDisplay();
        videoPlayer.setDisplayMirrored(videoOrientationFront);
        cameraManager.startPreviewForRecording(videoPlayer, videoRecorder, videoOrientationFront ? OBCameraManager.CAMERA_FRONT : OBCameraManager.CAMERA_BACK);

    }

    public void finishRecording() throws Exception {
        if (recording) {
            recording = false;
            videoRecorder.stopRecording();
            cameraManager.stopPreview();
            playSFX("click");

            try {
                Bitmap bitmap = getFirstFrameForVideo(videoFilePath);
                Matrix m = new Matrix();
                float thumbScale = 0.3f;
                m.preScale((videoOrientationFront ? -1 : 1) * thumbScale, thumbScale);
                Bitmap dst = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), m, false);

                dst.setDensity(DisplayMetrics.DENSITY_DEFAULT);
                FileOutputStream out = new FileOutputStream(thumbnailFilePath);
                dst.compress(Bitmap.CompressFormat.JPEG, 90, out);
                out.close();

                String mediaData = PreferencesManager.getInstance().getPlayZoneMediaManager()
                        .getVideoDataString(
                                thumbnalFileName,
                                videoFileName,
                                String.valueOf(videoOrientationFront)
                        );

                OBUtils.runOnOtherThread(this::animateRecordFinish);

                Bundle additionalData = new Bundle();
                additionalData.putString("mediaData", mediaData);

                OBMainViewController.getInstance().sectionFin(this, additionalData);
            } catch (Exception e) {
                exitEvent();
            }
        }
    }


    public void animateRecordFinish() throws Exception {
        OBControl videoFrame = videoPlayer;
        float shrinkScale = 0.4f;
        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.propertyAnim("scaleX", (videoFrame.scaleX() > 0 ? 1 : -1) * shrinkScale, videoFrame),
                OBAnim.propertyAnim("scaleY", shrinkScale, videoFrame))
                , 0.3, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        waitForSecs(0.2f);
        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.rotationAnim((float) Math.toRadians(-360), videoFrame),
                OBAnim.moveAnim(OB_Maths.locationForRect(-0.5f, 0.5f, bounds()), videoFrame)), 0.5, true, OBAnim.ANIM_EASE_IN, this);
        if (!this._aborting)
            exitEvent();
    }


    public void animateRecordingPulse() {
        final OBSectionController controller = this;
        OBUtils.runOnOtherThread(() -> {
            OBGroup recordingControl = (OBGroup) objectDict.get("recording_pulse");
            lockScreen();
            screenOverlay.hide();
            objectDict.get("camera_icon").hide();
            recordingControl.show();
            OBMainViewController.getInstance().topLeftButton.hide();

            unlockScreen();
            OBControl pulse = recordingControl.objectDict.get("pulse");
            float scale = pulse.scale();
            while (recording && !_aborting) {
                lockScreen();
                pulse.setScale(scale);
                pulse.setOpacity(1);

                unlockScreen();
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.scaleAnim(2f, pulse), OBAnim.opacityAnim(0, pulse)), 2, true, OBAnim.ANIM_EASE_OUT, controller);

            }

        });
    }

    public Bitmap getFirstFrameForVideo(String vidPath) throws IOException {
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        mmr.setDataSource(vidPath);
        Bitmap bitmap = mmr.getFrameAtTime(0);
        mmr.release();
        return bitmap;

    }

   /* @Override
    public void onResume()
    {
        videoRecorder.onResume();
        videoPlayer.onResume();
        cameraManager.onResume();
        super.onResume();
    }*/

    @Override
    public void onPause() {
        if (recording) {
            recording = false;
            videoRecorder.stopRecording();
        }
        this.exitEvent();

    }


}
