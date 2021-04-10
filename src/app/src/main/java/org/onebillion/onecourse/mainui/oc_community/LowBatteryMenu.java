package org.onebillion.onecourse.mainui.oc_community;

import android.annotation.SuppressLint;
import android.graphics.PointF;

import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.controls.OBGroup;
import org.onebillion.onecourse.controls.OBPresenter;
import org.onebillion.onecourse.mainui.OBSectionController;
import org.onebillion.onecourse.mainui.OC_Menu;
import org.onebillion.onecourse.savadd.KCIS_ConfigManager;
import org.onebillion.onecourse.utils.OBAnim;
import org.onebillion.onecourse.utils.OBAnimationGroup;
import org.onebillion.onecourse.utils.OBMisc;
import org.onebillion.onecourse.utils.OBSystemsManager;
import org.onebillion.onecourse.utils.OBUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class LowBatteryMenu extends OC_Menu implements ILowBatteryMenu {
    public static String ClassName = "LowBatteryMenu";
    private OBPresenter presenter;
    private final AtomicBoolean wasCharging = new AtomicBoolean(false);
    private final AtomicInteger chargingAction = new AtomicInteger(ChargingAction.NoAction.value);

    @Override
    public String sectionName() {
        return "menu_lock";

    }

    @Override
    public String sectionAudioName() {
        return "szlock";

    }

    @Override
    public int buttonFlags() {
        return 0;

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

        wasCharging.set(false);
        chargingAction.set(ChargingAction.NoAction.value);
    }

    @Override
    public void start() {
        OBUtils.runOnOtherThread(() -> demo(true));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (status() == STATUS_IDLE) {
            OBUtils.runOnOtherThread(() -> demo(false));
        }
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(LowBatteryMenu.ClassName, appCode,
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
    public void refresh() {
        OBUtils.runOnOtherThread(() -> demo(false));
    }

    private void demo(boolean firstTime) throws Exception {
        ChargingAction action = updateChargingState(firstTime);
        if (action == ChargingAction.NoAction) return;
        waitForSecs(1);
        if (OBSystemsManager.sharedManager.isBatteryCharging()) {
            demo_battery(action);
        } else {
            demo_presenter_battery();
        }
    }

    private ChargingAction updateChargingState(boolean firstTime) {
        boolean isCharging = OBSystemsManager.sharedManager.isBatteryCharging();
        boolean wc = wasCharging.get();
        ChargingAction newAction;
        if (wc == isCharging && !firstTime) {
            newAction = ChargingAction.NoAction;
        } else {
            newAction = isCharging ? ChargingAction.IsChargingNow : ChargingAction.NotCharging;
        }
        chargingAction.set(newAction.value);
        wasCharging.set(isCharging);
        return newAction;
    }

    private void demo_battery(ChargingAction action) throws Exception {
        setStatus(STATUS_BUSY);

        if (action == ChargingAction.IsChargingNow) {
            setTabletStatus(0);
            animateCharging();
        } else {
            setTabletStatus(1);
            animateCable();
        }

//        try {
//            if (!this._aborting)
//                OBSystemsManager.sharedManager.screenLock();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        setTabletStatus(-1);
        setStatus(STATUS_IDLE);
    }

    @SuppressWarnings("ConstantConditions")
    private void animateCharging() throws Exception {
        OBControl cable = objectDict.get("cable");
        cable.setPosition((PointF) cable.propertyValue("dest_loc"));
        cable.show();
        OBGroup tablet = (OBGroup) objectDict.get("tablet");
        OBControl chargingLight = tablet.objectDict.get("level_0");
        for (int i = 0; i < 3; i++) {
            chargingLight.hide();
            waitForSecs(0.5);
            chargingLight.show();
            waitForSecs(0.5);
        }
    }

    @SuppressWarnings("ConstantConditions")
    private void animateCable() throws Exception {
        OBControl cable = objectDict.get("cable");
        for (int i = 0; i < 3; i++) {
            cable.setRight(0);
            cable.show();
            PointF targetLoc = (PointF) cable.propertyValue("dest_loc");
            OBAnimationGroup.runAnims(Arrays.asList(OBAnim.moveAnim(targetLoc, cable)), 2f, true, OBAnim.ANIM_EASE_OUT, this);
            waitForSecs(1);
        }
    }

    private void demo_presenter_battery() throws Exception {
        setStatus(STATUS_BUSY);

        walkPresenterIn((PointF) presenter.control.propertyValue("start_loc"), true);
        waitForSecs(0.3f);
        presenter.speak((List<Object>) (Object) getAudioForScene("battery", "DEMO"), this);
        waitForSecs(0.3f);
        presenter.moveHandfromIndex(0, 4, 0.5);
        final OBSectionController controller = this;
        OBUtils.runOnOtherThread(() -> presenter.speak((List<Object>) (Object) getAudioForScene("battery", "DEMO2"), controller));

        animateCable();

        walkPresenterOut();
        try {
            if (!this._aborting)
                OBSystemsManager.sharedManager.screenLock();
        } catch (Exception e) {

        }
        setTabletStatus(-1);
        setStatus(STATUS_IDLE);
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
                tablet.objectDict.get(String.format("level_%d", status)).show();
            unlockScreen();
        }
    }

    private enum ChargingAction {
        NoAction(0),
        IsChargingNow(1),
        NotCharging(2);

        private final int value;

        ChargingAction(int value) {
            this.value = value;
        }
    }
}
