package org.onebillion.onecourse.mainui.menu;

import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
import android.view.View;

import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.model.OBFont;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.controller.OBMainViewController;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ListMenu extends OC_Menu implements IListMenu {
    public static String ClassName = "ListMenu";
    private OBControl screenOverlay;
    private OnButtonClickEvent action;
    private LinkedHashMap<Long, List<OBControl>> buttonGroups = new LinkedHashMap<>();
    private List<String> groupNames = new ArrayList<>();

    @Override
    public int buttonFlags() {
        PreferencesManager prefs = new PreferencesManager(MainActivity.mainActivity);
        long currentUser = prefs.getUnitExtraDataManager().getCurrentUser();
        long activeListId = prefs.getUnitExtraDataManager().getActiveStudyList(currentUser);
        if (activeListId != -1)
            return OBMainViewController.SHOW_TOP_LEFT_BUTTON;
        else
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
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(ListMenu.ClassName, appCode,
                            true, true, null);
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
        if (status() == STATUS_AWAITING_CLICK || status() == STATUS_IDLE) {
            final OBControl button = finger(0, 1, getAllButtons(), pt);
            if (button != null) {
                setStatus(STATUS_BUSY);
                OBUtils.runOnOtherThread(() -> {
                    playAudio(null);
                    button.highlight();
                    if (this.action != null) {
                        this.action.onClick(
                                (long) button.propertyValue("groupId"),
                                (Command) button.propertyValue("command")
                        );
                    }
                });
            }
        }
    }

    ///////////////////// BUTTONS ////////////////////////////

    @Override
    public void createGroup(long id, String name) {
        List<OBControl> group = new ArrayList<>();
        groupNames.add(name);
        buttonGroups.put(id, group);
    }

    @Override
    public void createButton(long groupId, Command buttonCommand) {
        OBControl button = new OBControl();
        button.setProperty("command", buttonCommand);
        button.setProperty("groupId", groupId);

        List<OBControl> group = buttonGroups.get(groupId);
        if (group != null) {
            group.add(button);
        }
        buttonGroups.put(groupId, group);
    }

    @Override
    public void setOnButtonClickListener(OnButtonClickEvent action) {
        this.action = action;
    }

    @Override
    public void refreshGroups() {
        lockScreen();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;
        int screenHeight = displayMetrics.heightPixels;

        RectF base = new RectF(0, 0, screenWidth, screenHeight);

        float sectionWidth = base.width() / buttonGroups.size();
        int index = 0;
        for (Map.Entry<Long, List<OBControl>> entry : buttonGroups.entrySet()) {
            RectF section = new RectF(sectionWidth * index, base.top,
                    sectionWidth * (index + 1), base.bottom);
            OBControl group = new OBControl();

            float horizontalMargin = section.width() / 16;
            float groupWidth = section.width() - horizontalMargin;
            float groupHeight = section.height() / 2;
            group.setFrame(section.left + horizontalMargin,
                    section.height() / 2 - groupHeight / 2,
                    section.left + groupWidth,
                    groupHeight + (section.height() / 2 - groupHeight / 2));

            group.setBorderWidth(10f);
            group.setBorderColor(Color.rgb(212, 148, 0));
            group.setZPosition(70);
            group.show();
            attachControl(group);

            Typeface font = OBUtils.standardTypeFace();
            float textSize = applyGraphicScale(50);
            OBFont obFont = new OBFont(font,textSize);
            OBLabel groupName = new OBLabel(groupNames.get(index), obFont);
            groupName.setColour(Color.BLACK);
            groupName.sizeToBoundingBox();
            groupName.setPosition(group.left() + group.width() / 2,
                    group.top());
            groupName.setBackgroundColor(Color.WHITE);
            groupName.setZPosition(80);
            groupName.show();
            attachControl(groupName);

            float buttonMargin = group.width() / 20;
            float sectionHeight = group.height() / 2;
            int buttonIndex = 1;
            List<OBControl> buttons = entry.getValue();
            for (OBControl button : buttons) {
                Command command = (Command) button.propertyValue("command");
                RectF rectF = new RectF(group.left() + buttonMargin,
                        group.bottom() - (sectionHeight * buttonIndex) + (buttonIndex == 1 ? buttonMargin / 2 : buttonMargin),
                        group.right() - buttonMargin,
                        group.bottom() - (buttonIndex == 1 ? buttonMargin : buttonMargin / 2) - (sectionHeight * (buttonIndex - 1)));
                button.setFrame(rectF);
                button.setZPosition(80);
                switch (command) {
                    case START:
                        button.setBackgroundColor(Color.rgb(0, 191, 19));
                        break;
                    case CONTINUE:
                        button.setBackgroundColor(Color.BLUE);
                        break;
                    case START_OVER:
                        button.setBackgroundColor(Color.RED);
                        break;
                }
                button.show();
                attachControl(button);

                OBLabel buttonText = new OBLabel(command.getValue(), obFont);
                buttonText.setColour(Color.WHITE);
                buttonText.sizeToBoundingBox();
                buttonText.setPosition(button.left() + button.width() / 2,
                        button.top() + button.height() / 2);
                buttonText.setZPosition(90);
                buttonText.show();
                attachControl(buttonText);

                buttonIndex += 1;
            }

            index += 1;
        }

        unlockScreen();
    }

    private List<OBControl> getAllButtons() {
        ArrayList<OBControl> temp = new ArrayList<>();
        for (Map.Entry<Long, List<OBControl>> entry : buttonGroups.entrySet()) {
            temp.addAll(entry.getValue());
        }
        return temp;
    }
}
