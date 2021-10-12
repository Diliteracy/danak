package org.onebillion.onecourse.mainui.menu;

import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBPresenter;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.core.date.DayHelper;
import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBSystemsManager;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DisallowHourMenu extends OC_Menu implements IDisallowHourMenu {
    public static String ClassName = "DisallowHourMenu";
    private OBPresenter presenter;
    private SecretDialog secretDialog;

    @Override
    public int buttonFlags() {
        return 0;
    }

    @Override
    public String sectionName() {
        return "menu_lock";
    }

    @Override
    public String sectionAudioName() {
        return "szlock";
    }

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master");
        loadEvent("lock");
        loadNightSky(false);

        presenter = OBPresenter.characterWithGroup((OBGroup) objectDict.get("presenter"));
        presenter.control.setZPosition(200);
        presenter.control.setProperty("start_loc", OBMisc.copyPoint(presenter.control.position()));
        presenter.faceFront();
        presenter.control.setRight(0);
        presenter.control.setProperty("end_loc", OBMisc.copyPoint(presenter.control.position()));

        secretDialog = new SecretDialog(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (status() == STATUS_IDLE) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                waitForSecs(1);
                demo_locked();
            });
        }
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(DisallowHourMenu.ClassName, appCode,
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
        secretDialog.checkSecretTouchBox(pt);
    }

    @Override
    public SecretDialog getSecretDialog() {
        return secretDialog;
    }

    private void loadNightSky(boolean show) {
        if (show)
            showControls("night_.*");
        else
            hideControls("night_.*");

        lockScreen();
        int moonPhase = DayHelper.getCurrentMoonPhase();
        OBGroup moon = (OBGroup) objectDict.get("night_moon");
        moon.setRotation((float) Math.toRadians(70));
        OBControl cover3 = moon.objectDict.get("cover_3"); //moon colour
        OBControl cover2 = moon.objectDict.get("cover_2"); //night sky colour
        OBControl cover1 = moon.objectDict.get("cover_1"); // half moon
        OBControl moonDisc = moon.objectDict.get("moon");
        moon.showMembers("cover_.*");
        cover3.setScaleX(1);
        cover2.setScaleX(1);
        cover3.setOpacity(1);
        cover2.setOpacity(1);

        if (moonPhase == 0) {
            moon.setOpacity(0);
            unlockScreen();
            return;
        } else {
            moon.setOpacity(1);
        }

        if (moonPhase == 15) {
            moon.hideMembers("cover_.*");
        } else {
            if (moonPhase < 15) {
                if (moonPhase < 8)
                    cover3.setOpacity(0);
                else
                    cover2.setOpacity(0);

                cover1.setRight(moonDisc.position().x);

                if (moonPhase < 8)
                    cover2.setScaleX(OB_Maths.easeout(1.0f - (moonPhase / 8.0f)));
                else
                    cover3.setScaleX(OB_Maths.easeout((moonPhase - 7.0f) / 8.0f));
            } else {
                if (moonPhase > 22)
                    cover3.setOpacity(0);
                else
                    cover2.setOpacity(0);

                cover1.setLeft(moonDisc.position().x);

                if (moonPhase > 22)
                    cover2.setScaleX(OB_Maths.easeout((moonPhase - 22.0f) / 8.0f));
                else
                    cover3.setScaleX(OB_Maths.easeout(1.0f - ((moonPhase - 15.0f) / 8.0f)));
            }
        }

        for (OBControl star : filterControls("night_star_.*"))
            star.setOpacity(0.2f + 0.8f * (OB_Maths.randomInt(1, 10) / 10.0f));
        unlockScreen();
    }

    private void animateNightStarsTwinkle() {
        List<OBAnim> anims = new ArrayList<>();
        for (OBControl star : filterControls("night_star_.*")) {
            float targetOpacity = 1;
            if (star.opacity() <= 0.5)
                targetOpacity = 0.55f + 0.45f * (OB_Maths.randomInt(1, 10) / 10.0f);
            else
                targetOpacity = 0.5f - 0.4f * (OB_Maths.randomInt(1, 10) / 10.0f);

            anims.add(OBAnim.opacityAnim(targetOpacity, star));
        }
        OBAnimationGroup.runAnims(anims, 1, true, OBAnim.ANIM_LINEAR, this);
    }

    private void animateNightSky() {
        while (true)
            animateNightStarsTwinkle();
    }

    private void animateNightSkyOn() {
        List<OBAnim> anims = new ArrayList<>();
        OBControl bg = objectDict.get("background_night");
        lockScreen();
        showControls("night_.*");
        for (OBControl con : filterControls("night_.*")) {
            anims.add(OBAnim.opacityAnim(con.opacity(), con));
            con.setOpacity(0);
        }
        bg.show();
        bg.setOpacity(0);

        unlockScreen();
        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.opacityAnim(1, bg)), 0.7
                , true, OBAnim.ANIM_LINEAR, this);
        OBAnimationGroup.runAnims(anims, 0.7
                , true, OBAnim.ANIM_LINEAR, this);
    }

    private void walkPresenterIn(PointF pt, boolean flipped) {
        if (Math.abs(pt.x - presenter.control.position().x) < applyGraphicScale(10))
            return;
        if (presenter.control.hidden) {
            presenter.control.setPosition((PointF) presenter.control.propertyValue("end_loc"));
            presenter.control.show();
        }
        presenter.walk(pt);

        if (flipped)
            presenter.faceFrontReflected();
        else
            presenter.faceFront();
    }

    private void walkPresenterOut() {
        presenter.walk((PointF) presenter.control.propertyValue("end_loc"));
        presenter.control.hide();

    }

    private void demo_locked() {
        setStatus(STATUS_BUSY);
        animateNightSky();
        try {
            if (!this._aborting)
                OBSystemsManager.sharedManager.screenLock();
        } catch (Exception e) {

        }
        setStatus(STATUS_IDLE);
    }

    //////////////// PRESENTER ///////////////////

    @Override
    public void sayItsGettingLate(String presenterName) {
        try {
            OBUtils.runOnOtherThread(() -> {
                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toUpperCase() + "_";

                waitForSecs(1);
                setStatus(STATUS_BUSY);
                playSfxAudio("chime", true);
                walkPresenterIn((PointF) presenter.control.propertyValue("start_loc"), false);
                waitForSecs(0.3f);
                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(presenterPrefix + "lock",
                                "DEMO"), this);
                waitForSecs(0.3f);
                walkPresenterOut();
                animateNightSkyOn();
                animateNightSky();
                try {
                    if (!this._aborting)
                        OBSystemsManager.sharedManager.screenLock();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                setStatus(STATUS_IDLE);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
