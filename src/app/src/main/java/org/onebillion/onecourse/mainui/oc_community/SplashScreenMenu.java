package org.onebillion.onecourse.mainui.oc_community;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.view.View;

import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.mainui.OC_Menu;
import org.onebillion.onecourse.savadd.KCIS_ConfigManager;
import org.onebillion.onecourse.utils.OBAnim;
import org.onebillion.onecourse.utils.OBAnimationGroup;
import org.onebillion.onecourse.utils.OBUtils;
import org.onebillion.onecourse.utils.OB_Maths;

import java.util.Arrays;
import java.util.List;

public class SplashScreenMenu extends OC_Menu implements ISplashScreenMenu {
    public static String ClassName = "SplashScreenMenu";
    private OBControl screenOverlay;
    private OnClickEvent action;
    private Remus remus;

    @Override
    public void setOnClickListener(OnClickEvent action) {
        this.action = action;
    }

    @Override
    public int buttonFlags() {
        return 0;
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

        // create a remus
        remus = new Remus(this);
    }

    @Override
    public void start() {
        try {
            OBUtils.runOnOtherThread(this::demo_button);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(SplashScreenMenu.ClassName, appCode,
                            false, true, null, true);
        }
    }

    @Override
    public void close(Runnable success) {
        setStatus(STATUS_EXITING);
        killAnimations();
        playAudio(null);
        _aborting = true;
        OBUtils.runOnMainThread(() -> {
            stopAllAudio();
            success.run();
        });
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() != STATUS_AWAITING_CLICK) return;

        final OBControl button = finger(0, 1, Arrays.asList(objectDict.get("button_start")), pt);
        if (button != null) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                button.highlight();
                if (this.action != null) {
                    try {
                        hide(button);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    this.action.onClick();
                }
            });
            return;
        }
        remus.checkSecretTouchBox(pt);
    }

    @Override
    public Remus getRemus() {
        return remus;
    }

    private void demo_button() throws Exception {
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

        // make sara say something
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
            playAudioQueued(OBUtils.insertAudioInterval(getAudioForScene("button", "REMIND"), 300), true);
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
