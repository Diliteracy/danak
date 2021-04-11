package org.onebillion.onecourse.mainui.menu;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.PointF;
import android.os.SystemClock;
import android.util.MutableBoolean;
import android.view.View;

import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.mainui.controller.OBMainViewController;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.thread.OBRunnableSyncUI;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.core.model.OB_MutFloat;
import org.onebillion.onecourse.core.utils.ScrollingHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by michal on 13/03/2017.
 * Modified by Mohammad Hanifi
 */

public class LibraryMenu extends OC_Menu implements ILibraryMenu {
    public static String ClassName = "LibraryMenu";
    private List<OBGroup> levelGroups;
    private OBGroup currentGroup;
    private OBControl currentIcon;
    private PointF snapLoc;
    private float limitLeft, limitRight, snapDist, touchLeft, touchRight;

    private OnBookIconClickEvent onBookIconClickEvent;

    @Override
    public void open() {
        new OBRunnableSyncUI() {
            @Override
            public void ex() {
                KCIS_ConfigManager.getInstance().updateConfigPaths("oc-community",
                        false, "fa");
                MainViewController().pushViewControllerWithNameConfig(LibraryMenu.ClassName,
                        "oc-community", true, true, "library");
            }
        }.run();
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
    public int buttonFlags() {
        return OBMainViewController.SHOW_TOP_LEFT_BUTTON;
    }

    @Override
    public void prepare() {
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadEvent("master");
        setSceneXX(currentEvent());

        OBGroup border1 = (OBGroup) objectDict.get("border_1");
        OBGroup border2 = (OBGroup) objectDict.get("border_2");
        OBControl icon = objectDict.get("icon");
        border1.setZPosition(100);
        border2.setZPosition(100);
        OBControl border1con = border1.objectDict.get("border_1");

        snapLoc = OB_Maths.locationForRect(1f, 0.5f, border1con.getWorldFrame());
        float dist = icon.width() * 0.4f;
        snapDist = icon.width() * 0.2f;
        limitLeft = border1.right() + dist;
        limitRight = border2.left() - dist;
        touchLeft = border1.right();
        touchRight = border2.left();
    }

    @Override
    public void touchDownAtPoint(final PointF pt, View v) {
        if (status() == STATUS_WAITING_FOR_DRAG) {
            final OBControl level = finger(-1, -1, filterControls("level_.*"), pt);
            if (level != null) {
                setStatus(STATUS_BUSY);
                OBUtils.runOnOtherThread(() -> {
                    OBGroup group = (OBGroup) level.propertyValue("books");
                    if (group == null) return;
                    //
                    currentIcon = finger(-1, -1, group.members, pt);
                    dragOffset = OB_Maths.DiffPoints(group.position(), pt);
                    currentGroup = group;
                    currentGroup.setProperty("touch_loc", pt);
                    if (currentGroup.isEnabled()) {
                        ScrollingHelper.prepareForScrollMeasureTickValue(currentGroup, 0.0025f, 0.99f,
                                applyGraphicScale(0.08f), applyGraphicScale(0.08f));

                    }
                    long time = setStatus(STATUS_DRAGGING);
                    currentGroup.setProperty("time", time);
                });
            }
        }

    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING && currentGroup != null && currentGroup.isEnabled()) {
            float x = OB_Maths.AddPoints(pt, dragOffset).x;
            setBookLine(currentGroup, x);
            ScrollingHelper.measureScrollSpeed(currentGroup);
        }

    }

    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
        if (status() == STATUS_DRAGGING && currentGroup != null) {
            setStatus(STATUS_BUSY);
            final OBGroup curGroup = currentGroup;
            final OBControl curIcon = currentIcon;
            currentGroup = null;
            currentIcon = null;
            OBUtils.runOnOtherThread(() -> checkGroupIcon(pt, curGroup, curIcon));

        }

    }

    private void checkGroupIcon(PointF pt, final OBGroup curGroup, final OBControl curIcon) throws Exception {
        long currTime = SystemClock.currentThreadTimeMillis();
        PointF lastPosition = (PointF) curGroup.propertyValue("touch_loc");
        if (curIcon != null && (currTime - (long) curGroup.propertyValue("time")) < 1
                && Math.abs(lastPosition.x - pt.x) < snapDist && pointTouchAccepted(pt)
                && pointTouchAccepted(lastPosition)) {
            curIcon.highlight();
            onBookIconClickEvent.onBookIconClick();
            OBUtils.runOnOtherThreadDelayed(1, curIcon::lowlight);
        }
        long time = setStatus(STATUS_WAITING_FOR_DRAG);
        if (!curGroup.isEnabled())
            return;
        curGroup.setProperty("time", time);
        MutableBoolean finished = new MutableBoolean(false);
        while (!this._aborting && !finished.value && time == (long) curGroup.propertyValue("time")) {
            if (time == (long) curGroup.propertyValue("time")) {
                PointF pos = ScrollingHelper.nextScrollingLocation(curGroup, finished);
                if (!setBookLine(curGroup, pos.x))
                    finished.value = true;

            }
            waitForSecs(0.001f);
        }
        if (!this._aborting)
            snapClosest(time, curGroup, false);
    }

    private boolean pointTouchAccepted(PointF pt) {
        return pt.x > touchLeft && pt.x < touchRight;
    }

    private void animateBooksOn() throws Exception {
        List<OBAnim> anims = new ArrayList<>();
        for (OBGroup bookLine : levelGroups) {
            if (bookLine.isEnabled())
                anims.add(OBAnim.moveAnim((PointF) bookLine.propertyValue("start_loc"), bookLine));
        }

        for (OBAnim anim : anims) {
            boolean isLast = anims.get(anims.size() - 1) == anim;
            OBAnimationGroup.runAnims(Collections.singletonList(anim), 1, isLast, OBAnim.ANIM_EASE_OUT, this);
            if (!isLast)
                waitForSecs(0.5f);

        }

    }

    private boolean setBookLine(OBGroup bookLine, float x) {
        PointF pos = OBMisc.copyPoint(bookLine.position());
        float width = bookLine.width() * 0.5f;
        if (x + width <= limitRight) {
            pos.x = limitRight - width;
            lockScreen();
            bookLine.setPosition(pos);
            unlockScreen();
            return false;
        } else if (x - width >= limitLeft) {
            pos.x = limitLeft + width;
            lockScreen();
            bookLine.setPosition(pos);
            unlockScreen();
            return false;
        } else {
            pos.x = x;
            lockScreen();
            bookLine.setPosition(pos);
            unlockScreen();
            return true;
        }
    }

    private void snapClosest(long time, OBGroup bookLine, boolean instant) throws Exception {
        if (bookLine.left() >= limitLeft - snapDist || bookLine.right() < (limitRight + snapDist))
            return;

        OBControl icon = OBMisc.nearestControlToPoint(bookLine.members, convertPointToControl(snapLoc, bookLine));
        if (icon == null) {
            return;
        }
        float dist = OB_Maths.locationForRect(0.5f, 0.5f, icon.getWorldFrame()).x - snapLoc.x;
        if (instant) {
            lockScreen();
            bookLine.setPosition(bookLine.position().x - dist, bookLine.position().y);
            unlockScreen();
        } else {
            float width = icon.width() * 0.5f;
            PointF startPos = OBMisc.copyPoint(bookLine.position());
            float frac = 0;
            long starttime = System.currentTimeMillis();
            float duration = 0.35f * Math.abs(dist) / width;
            if (duration <= 0)
                return;
            else if (duration < 0.05f)
                duration = 0.05f;

            while (time == (long) bookLine.propertyValue("time") && frac < 1) {
                frac = (System.currentTimeMillis() - starttime) / (duration * 1000);
                frac = OB_Maths.easein(frac);
                lockScreen();
                bookLine.setPosition(startPos.x - dist * frac, bookLine.position().y);
                unlockScreen();
                waitForSecs(0.005f);

            }
        }

    }

    private PointF lineLocation(OBGroup bookLine, int index) {
        PointF loc = OBMisc.copyPoint(bookLine.position());
        if (index < bookLine.members.size()) {
            OBControl centerIcon = bookLine.members.get(index);
            PointF centerLoc = centerIcon.getWorldPosition();
            loc.x -= centerLoc.x - snapLoc.x;
        }
        return loc;
    }

    ///////////////////////// BOOKS //////////////////////////

    @Override
    public void createBookIcons(List<String> iconPaths) {
        OBUtils.runOnOtherThread(() -> {
            try {
                int divide = iconPaths.size() / 3;
                int reminder = iconPaths.size() % 3;
                List<ArrayList<String>> icons = new ArrayList<>();
                icons.add(new ArrayList<>(iconPaths.subList(0, divide))); // level 1
                icons.add(new ArrayList<>(iconPaths.subList(divide, divide * 2))); // level 2
                icons.add(new ArrayList<>(iconPaths.subList(divide * 2, divide * 3))); // level 3
                while (reminder != 0) {
                    icons.get(2).add(iconPaths.get(iconPaths.size() - reminder)); // add reminder(s) to level 3
                    reminder--;
                }
                levelGroups = new ArrayList<>();
                OBControl icon = objectDict.get("icon");
                int level = 1;
                int locIndex = 0;
                for (int i = 0; i < icons.size(); i++) {
                    List<String> booksLevel = icons.get(i);
                    @SuppressLint("DefaultLocale") OBControl levelControl = objectDict.get(String.format("level_%d", level));
                    PointF startPoint = OBMisc.copyPoint(levelControl.position());
                    startPoint.x = icon.position().x;
                    List<OBControl> bookIcons = new ArrayList<>();
                    int index = 0;
                    lockScreen();
                    for (String iconPath : booksLevel) {
                        OBImage bookIcon = getBookIcon(iconPath);
                        PointF loc = OBMisc.copyPoint(startPoint);
                        loc.x += index * 1.2 * bookIcon.width();
                        bookIcon.setPosition(loc);
                        bookIcons.add(bookIcon);
                        index++;
                    }
                    OBGroup group = new OBGroup(bookIcons);
                    group.setShouldTexturise(false);

                    attachControl(group);

                    group.setZPosition(20);
                    levelGroups.add(group);
                    int currentLoc = OB_Maths.randomInt(1, booksLevel.size() > 7 ? booksLevel.size() - 6 : 1);
                    if (group.width() < limitRight - limitLeft) {
                        PointF loc = OBMisc.copyPoint(group.position());
                        loc.x = OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()).x;
                        group.setPosition(loc);
                        group.disable();
                    } else {
                        setBookLine(group, lineLocation(group, currentLoc).x);
                        locIndex++;
                        group.enable();
                    }
                    levelControl.setProperty("books", group);
                    group.setProperty("snap_loc", startPoint);
                    group.setProperty("start_loc", OBMisc.copyPoint(group.position()));
                    level++;
                    if (group.isEnabled())
                        setBookLine(group, lineLocation(group, locIndex % 2 == 0 ? currentLoc - 1 : currentLoc + 1).x);
                    unlockScreen();
                }
                animateBooksOn();
                setStatus(STATUS_WAITING_FOR_DRAG);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void setOnBookIconClickEventListener(OnBookIconClickEvent action) {
        onBookIconClickEvent = action;
    }

    private OBImage getBookIcon(String iconPath) {
        OBImage icon = null;
        if (iconPath != null) {
            OB_MutFloat fileScale = new OB_MutFloat(1.0f);
            Bitmap bitmap = OBImageManager.sharedImageManager().bitmapForPath(iconPath, fileScale);
            if (bitmap != null)
                icon = new OBImage(bitmap);
        }

        if (icon == null) {
            icon = loadImageWithName("icon_default", new PointF(0, 0), this.boundsf());
        }

        icon.setRasterScale(2);
        icon.setZPosition(20);
        OBControl ic = objectDict.get("icon");
        icon.setScale(icon.scale() * ic.width() / icon.width());

        return icon;
    }
}
