package org.onebillion.onecourse.mainui.menu;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.animation.OBAnim;
import org.onebillion.animation.OBAnimationGroup;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.onecourse.OC_Menu;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBUtils;
import org.onebillion.utils.OB_Maths;
import org.onebillion.widget.OBControl;

import java.util.Arrays;
import java.util.List;

public class SplashScreenMenu extends OC_Menu implements ISplashScreenMenu {
    public static String ClassName = "SplashScreenMenu";
    private OBControl screenOverlay;
    private OnClickEvent action;
    private SecretDialog secretDialog;

    @Override
    public void setOnClickListener(OnClickEvent action) {
        this.action = action;
    }

    @Override
    public String sectionName() {
        return "menu";
    }

    @Override
    public String sectionAudioName() {
        return "instructions";
    }

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();

        // show white background
        screenOverlay = new OBControl();
        screenOverlay.setFrame(new RectF(bounds()));
        screenOverlay.setBackgroundColor(Color.WHITE);
        screenOverlay.setZPosition(60);
        attachControl(screenOverlay);
        screenOverlay.show();


        // load new_day from xml and hide the big button
        if (!objectDict.containsKey("button_start")) {
            loadEvent("new_day");
            objectDict.get("button_start").setZPosition(60.5f);
        }
        objectDict.get("button_start").setOpacity(0);

        secretDialog = new SecretDialog(this);
    }

    @Override
    public void open(int buttonFlags, String parameters) {
        super.open(buttonFlags, parameters);

        String appCode = ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            ConfigManager.getInstance()
                    .updateConfigPaths("menu", true, "fa");
            OBMainViewController.getInstance()
                    .pushViewControllerWithInstance(this, false, true,
                            parameters, true);
        }
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() != STATUS_AWAITING_CLICK && status() != STATUS_IDLE) return;

        final OBControl button = finger(0, 1, Arrays.asList(objectDict.get("button_start")), pt);
        if (button != null) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                button.highlight();
                if (this.action != null) {
                    this.action.onClick();
                }
            });
            return;
        }
        secretDialog.checkSecretTouchBox(pt);
    }

    @Override
    public SecretDialog getSecretDialog() {
        return secretDialog;
    }

    @Override
    public void sayTouchTheBigButton() {
        try {
            OBUtils.runOnOtherThread(() -> {
                waitForSecs(0.5f);

                // animate logo
                playSFX("ting");
                OBControl button = objectDict.get("button_start");
                float startScale = button.scale();
                button.setScale(button.scale() * 1.2f);
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.scaleAnim(startScale, button),
                        OBAnim.opacityAnim(1, button)), 0.5, true, OBAnim.ANIM_EASE_OUT, this);

                // show the finger on screen
                waitForSecs(0.5f);
                loadPointer(POINTER_LEFT);
                movePointerToPoint(OB_Maths.locationForRect(0.7f, 1.1f, objectDict.get("button_start").frame()), 0.3f, true);

                // make presenter say something
                List<String> audios = getAudioForScene("button", "DEMO");
                playAudio(audios.get(0));
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time)) {
                    waitAudio();
                }

                // hide the finger
                detachControl(thePointer);
                thePointer = null;
                //thePointer.hide();
                if (!statusChanged(time)) {
                    waitForSecs(4f);
                }
                if (!statusChanged(time)) {
                    playAudioQueued(OBUtils.getInstance().insertAudioInterval(
                            getAudioForScene("button",
                                    "REMIND"), 300), true);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hide(OBControl button) throws Exception {
        waitForSecs(0.5f);
        screenOverlay.hide();
        if (objectDict.containsKey("button_start")) {
            detachControl(objectDict.get("button_start"));
            objectDict.remove("button_start");
        }
        button.lowlight();
    }
}
