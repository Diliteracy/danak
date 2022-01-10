package org.onebillion.onecourse.mainui.menu;

import android.graphics.Color;
import android.graphics.PointF;
import android.view.View;

import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.controller.OBMainViewController;
import org.onebillion.onecourse.mainui.controller.OBSectionController;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.unit.generic.OC_Generic;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.core.utils.OBUtils;

import java.util.List;
import java.util.Map;

/**
 * Created by alan on 06/12/15.
 */
public class OC_Menu extends OC_SectionController implements IMenu {
    String saveConfig;
    String saveLanguage;
    int buttonFlags = 0;

    @Override
    public int buttonFlags() {
        return buttonFlags;
    }

    @Override
    public void open(int buttonFlags, String parameters) {
        this.buttonFlags = buttonFlags;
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

    public void prepare() {
        if (params == null)
            params = "menu";
        //
        super.prepare();
        //
        saveConfig = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        saveLanguage = KCIS_ConfigManager.getInstance().getCurrentLanguage();
        //
        loadEvent("main");
        for (OBControl but : filterControls("but.*")) {
            if (but instanceof OBGroup) {
                ((OBGroup) but).outdent(applyGraphicScale(8));
            }
            //
            String labelValue = (String) but.attributes().get("label");
            if (labelValue != null) {
                OBControl background = new OBControl();
                background.setFrame(but.frame());
                background.setPosition(OC_Generic.copyPoint(but.position()));
                background.setBackgroundColor(Color.WHITE);
                background.setBorderColor(Color.BLUE);
                background.setBorderWidth(2.0f);
                background.setCornerRadius(20.0f);
                background.setZPosition(5.0f);
                background.disable();
                attachControl(background);
                //
                OBLabel label = OC_Generic.action_createLabelForControl(but, labelValue, 0.9f, false, OBUtils.standardTypeFace(), Color.BLACK, this);
                label.setZPosition(6.0f);
                label.disable();
                label.sizeToBoundingBox();
                attachControl(label);
            }
        }
        for (OBControl c : attachedControls)
            c.texturise(false, this);

        boolean permission1 = MainActivity.mainActivity.isAllPermissionGranted();
    }

    public void setSceneXX() {

    }

    @Override
    public void viewWillAppear(Boolean animated) {
        super.viewWillAppear(animated);
        for (OBControl c : filterControls("button.*"))
            c.lowlight();
        if (saveConfig != null) {
            KCIS_ConfigManager.getInstance().updateConfigPaths(saveConfig, false, saveLanguage);
        }
    }

    public void start() {
        super.start();
        setStatus(STATUS_IDLE);
    }

    OBControl findTarget(PointF pt) {
        for (OBControl c : sortedFilteredControls("button.*")) {
            if (c.containsPoint(pt))
                return c;
        }
        return null;
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() != STATUS_IDLE)
            return;
        OBControl c = findTarget(pt);
        if (c != null) {
            Map<String, Object> attrs = (Map<String, Object>) c.propertyValue("attrs");
            final String target = (String) attrs.get("target");
            if (target != null) {
                final String parm = (String) attrs.get("parm");
                final String lang = (String) attrs.get("lang");
                setStatus(STATUS_BUSY);
                c.highlight();
                String configName = (String) attrs.get("config");
                if (configName == null) {
                    String appDir = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
                    String[] comps = appDir.split("/");
                    configName = comps[0];
                } else {
                    KCIS_ConfigManager.getInstance().updateConfigPaths(configName, false, lang);
                }
                if (!MainActivity.mainViewController.pushViewControllerWithNameConfig(target, configName, true, true, parm))
                    setStatus(STATUS_IDLE);
                c.lowlight();
            }
        }
    }
}
