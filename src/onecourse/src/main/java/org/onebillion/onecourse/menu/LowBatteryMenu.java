package org.onebillion.onecourse.menu;

import android.annotation.SuppressLint;
import android.graphics.PointF;

import org.onebillion.animation.OBAnim;
import org.onebillion.animation.OBAnimationGroup;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.controller.OBSectionController;
import org.onebillion.onecourse.OC_Menu;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBMisc;
import org.onebillion.utils.OBSystemsManager;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBPresenter;

import java.util.Arrays;
import java.util.List;

public class LowBatteryMenu extends OC_Menu implements ILowBatteryMenu {
    public static String ClassName = "LowBatteryMenu";
    private OBPresenter presenter;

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

        loadEvent("battery");
        OBControl cable = objectDict.get("cable");
        //noinspection ConstantConditions
        cable.setProperty("dest_loc", OBMisc.copyPoint(cable.position()));

//        if (chargingState() == ChargingAction.IsChargingNow) {
//            setTabletStatus(0);
//        } else {
//            cable.setRight(0);
//            setTabletStatus(1);
//        }

        presenter = OBPresenter.characterWithGroup((OBGroup) objectDict.get("presenter"));
        presenter.control.setZPosition(200);
        presenter.control.setProperty("start_loc", OBMisc.copyPoint(presenter.control.position()));
        presenter.faceFront();
        presenter.control.setLeft(this.boundsf().right);
        presenter.control.setProperty("end_loc", OBMisc.copyPoint(presenter.control.position()));

    }

    @Override
    public void open(int buttonFlags, String parameters) {
        super.open(buttonFlags, parameters);

        ConfigManager.getInstance()
                .updateConfigPaths("menu", true, "fa");
        OBMainViewController.getInstance()
                .pushViewControllerWithInstance(this, false, true,
                        parameters, true);
    }

    public void showChargingAnimation() {
        OBUtils.runOnOtherThread(() -> {
            setStatus(STATUS_BUSY);

            presenter.speak(null, this);
            walkPresenterOut();

            setTabletStatus(0);
            try {
                animateCharging();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (status() == STATUS_BUSY)
                setStatus(STATUS_IDLE);
        });
    }


    public void presenterAskForCharging() {
        OBUtils.runOnOtherThread(() -> {
            setStatus(STATUS_DOING_DEMO);

            setTabletStatus(-1);
            objectDict.get("cable").setRight(0);

            if (status() == STATUS_DOING_DEMO)
                walkPresenterIn((PointF) presenter.control.propertyValue("start_loc"), true);
            try {
                waitForSecs(0.3f);
                if (status() == STATUS_DOING_DEMO)
                    presenter.speak(
                            (List<Object>) (Object) getAudioForScene(
                                    "battery", "DEMO"), this);
                waitForSecs(0.3f);
                if (status() == STATUS_DOING_DEMO)
                    presenter.moveHandfromIndex(0, 4, 0.5);
                final OBSectionController controller = this;
                if (status() == STATUS_DOING_DEMO)
                    OBUtils.runOnOtherThread(() -> presenter.speak(
                            (List<Object>) (Object) getAudioForScene(
                                    "battery", "DEMO2"), controller));

                if (status() == STATUS_DOING_DEMO)
                    animateCable();

            } catch (Exception e) {
                e.printStackTrace();
            }

            if (status() == STATUS_DOING_DEMO)
                walkPresenterOut();
            try {
                if (!this._aborting)
                    OBSystemsManager.sharedManager.screenLock();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (status() == STATUS_DOING_DEMO) {
                setTabletStatus(-1);
                setStatus(STATUS_IDLE);
            }
        });
    }


    @SuppressWarnings("ConstantConditions")
    private void animateCharging() throws Exception {
        OBControl cable = objectDict.get("cable");
        cable.setPosition((PointF) cable.propertyValue("dest_loc"));
        cable.show();
        OBGroup tablet = (OBGroup) objectDict.get("tablet");
        OBControl chargingLight = tablet.objectDict.get("level_0");
        for (int i = 0; i < 3; i++) {
            if (status() == STATUS_BUSY) {
                chargingLight.hide();
                waitForSecs(0.5);
                chargingLight.show();
                waitForSecs(0.5);
            }
        }
    }

    @SuppressWarnings("ConstantConditions")
    private void animateCable() throws Exception {
        OBControl cable = objectDict.get("cable");
        for (int i = 0; i < 3; i++) {
            if (status() == STATUS_DOING_DEMO) {
                cable.setRight(0);
                cable.show();
                PointF targetLoc = (PointF) cable.propertyValue("dest_loc");
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.moveAnim(targetLoc, cable)), 2f, true, OBAnim.ANIM_EASE_OUT, this);
                waitForSecs(1);
            }
        }
        if (status() == STATUS_DOING_DEMO)
            cable.setRight(0);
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

    @SuppressLint("DefaultLocale")
    private void setTabletStatus(int status) {
        if (objectDict.containsKey("tablet")) {
            lockScreen();
            OBGroup tablet = (OBGroup) objectDict.get("tablet");
            //noinspection ConstantConditions
            tablet.hideMembers("level_.*");
            if (status >= 0)
                //noinspection ConstantConditions
                tablet.objectDict.get(String.format("level_%s", status)).show();
            unlockScreen();
        }
    }

}
