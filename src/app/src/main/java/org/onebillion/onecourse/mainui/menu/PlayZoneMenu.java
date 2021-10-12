package org.onebillion.onecourse.mainui.menu;

import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.View;

import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimBlock;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.thread.OBRunnableSyncUI;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.controller.OBMainViewController;
import org.onebillion.onecourse.mainui.controller.OC_SectionController;
import org.onebillion.onecourse.mainui.controller.SessionController;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.opengl.OBRenderer;
import org.onebillion.onecourse.unit.oc_playzone.OC_Doodle;
import org.onebillion.onecourse.unit.oc_playzone.OC_PlayZoneTypewrite;
import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.widget.OBScrollingText;
import org.onebillion.onecourse.widget.OBShaderControl;
import org.onebillion.onecourse.widget.OBVideoPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Created by michal on 03/07/2017.
 * Modified by Mohammad Hanifi
 */

public class PlayZoneMenu extends OC_Menu implements IPlayZoneMenu {
    public static String ClassName = "PlayZoneMenu";
    private static final int VIDEO_BAR_SIZE = 20;
    private static final float MAX_SPEED = 0.6f;
    private static final float TICK_VALUE = 0.0025f;
    private static final float BUTTON_DEFORM_SCALE = 0.1f;
    private static final float TOUCH_TOLERANCE = 20;

    private boolean mediaIsPlaying, animateFloat, iconsScrollMode, iconsDeleteMode, boxTouchMode;
    private OBControl currentMediaLayer;
    private long lastFloatLoopTick, lastTouchTime, iconShakeStartTime;
    private PointF lastTouchPoint;
    private OBVideoPlayer videoPlayer;
    private RectF scrollHitBox;
    private float dragTravelDistance;
    private float leftLimit, rightLimit, topLimit, bottomLimit;

    private final List<OBImage> circleButtons = new ArrayList<>();
    private List<OBGroup> mediaThumbnails;
    private OBGroup mediaThumbnailsGroup = new OBGroup();
    private OnCircleButtonClickEvent onCircleButtonClickEvent;
    private OnMediaThumbnailClickEvent onMediaThumbnailClickEvent;
    private OnMediaDeleteButtonClickEvent onMediaDeleteButtonClickEvent;
    private ReentrantLock viewLock = new ReentrantLock();

    @Override
    public void open() {
        new OBRunnableSyncUI() {
            @Override
            public void ex() {
                String lang = KCIS_ConfigManager.getInstance().getCurrentLanguage();
                KCIS_ConfigManager.getInstance().updateConfigPaths("menu",
                        false, lang);

                StringBuffer stringBuffer = new StringBuffer("menu_playzone");
                stringBuffer.append("/intro=true");
                stringBuffer.append("/first=true");

                MainViewController()
                        .pushViewControllerWithNameConfig(PlayZoneMenu.ClassName,
                                "menu", false, true,
                                stringBuffer.toString());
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
    public void onPause() {
        super.onPause();
        if (currentMediaLayer != null) {
            if (currentMediaLayer.propertyValue("gradient_manager") != null)
                ((OBShaderControl) currentMediaLayer.propertyValue("gradient_manager")).stopAnimation();
            else if (currentMediaLayer == videoPlayer)
                videoPlayer.pause();

        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (currentMediaLayer != null) {
            if (currentMediaLayer.propertyValue("gradient_manager") != null)
                ((OBShaderControl) currentMediaLayer.propertyValue("gradient_manager")).startAnimation(this);
            else if (currentMediaLayer == videoPlayer)
                videoPlayer.start();
        }
    }

    @Override
    public String sectionName() {
        return "menu_playzone";
    }

    @Override
    public String sectionAudioName() {
        return "menu_playzone";
    }

    @Override
    public void render(OBRenderer renderer) {
        super.render(renderer);
    }

    @Override
    public void prepare() {
        //
        setStatus(STATUS_BUSY);
        super.prepare();
        loadFingers();
        loadAudioXML(getConfigPath("pzdefaultaudio.xml"));

        // todo-rewrite
//        fatController.loadBatteryIcon(this);

        OBControl btmLeft = objectDict.get("bottom_bar_left");
        OBControl btmRight = objectDict.get("bottom_bar_right");
        scrollHitBox = new RectF(btmLeft.right(), btmLeft.top(), btmRight.left(), btmLeft.bottom());


        OBControl backButton = objectDict.get("button_back");
        backButton.setZPosition(50);
        backButton.show();
        backButton.setProperty("activated", false);

        if (parameters != null)
            boxTouchMode = OBUtils.getBooleanValue(parameters.get("intro"));
        else
            boxTouchMode = false;

        objectDict.get("bottom_bar").setZPosition(20);
        objectDict.get("bottom_bar_gradient_left").setZPosition(49);
        objectDict.get("bottom_bar_gradient_right").setZPosition(49);
        objectDict.get("bottom_bar_left").setZPosition(50);
        objectDict.get("bottom_bar_right").setZPosition(50);
        if (boxTouchMode) {
            loadEvent("box");
            OBGroup box = (OBGroup) this.objectDict.get("box");
            // box.setScale(applyGraphicScale(0.9f));
            box.show();
            //box.setRasterScale(1.4f*box.scale());
            for (OBControl gemControl : box.filterMembers("gem_.*")) {
                OBGroup gemGroup = (OBGroup) gemControl;
                for (OBControl cont : gemGroup.filterMembers("glow.*")) {
                    cont.setOpacity(1);
                }
            }
        } else {
            showControls("bottom_bar.*");
            showControls("cloud_.*");
        }
        mediaThumbnails = new ArrayList<>();

        videoPlayer = null;

        mediaIsPlaying = false;
        if (boxTouchMode)
            mediaThumbnailsGroup.hide();
        mediaThumbnailsGroup.setProperty("animate", false);

        setControlSpeed(mediaThumbnailsGroup, 0.0f, 0.0f);
        leftLimit = 0;
        rightLimit = this.bounds().width();
        topLimit = 0;
        bottomLimit = objectDict.get("bottom_bar").top();
    }

    @Override
    public void start() {
        resetCircleButtonStatus();
    }

    @Override
    public void viewWillAppear(Boolean animated) {
        super.viewWillAppear(animated);
        //setButtons();
    }

    @Override
    public int buttonFlags() {
        return 0;
    }

    @Override
    public void touchDownAtPoint(PointF pt, View v) {
        if (status() == STATUS_AWAITING_CLICK) {
            if (mediaIsPlaying) {
                checkActiveMedia(pt);
            } else {
                dragTravelDistance = 0;
                if (!checkBackButtonDown(pt) &&
                        mediaThumbnails.size() > 0 && scrollHitBox.contains(pt.x, pt.y)) {
                    startMediaIconsDrag(pt);
                } else {
                    startButtonDrag(pt);
                }
            }
        }
    }

    @Override
    public void touchMovedToPoint(PointF pt, View v) {
        if (status() == STATUS_DRAGGING && target != null) {
            lockScreen();
            if (mediaIsPlaying) {
                if (currentMediaLayer.propertyValue("scrollable_text") != null) {
                    OBScrollingText scrollingText = (OBScrollingText) currentMediaLayer.propertyValue("scrollable_text");
                    PointF lastLoc = (PointF) scrollingText.propertyValue("last_drag");
                    PointF currentLoc = OB_Maths.AddPoints(pt, dragOffset);
                    setScrollableTextBoxOffset(scrollingText, scrollingText.yOffset() + (currentLoc.y - lastLoc.y));
                    measureDragSpeed(scrollingText, currentLoc);
                }
            } else if (iconsScrollMode) {
                setMediaIconsGroupLoc(OB_Maths.AddPoints(pt, dragOffset));
                measureDragSpeed(target);
            } else {
                setButtonLoc(target, OB_Maths.AddPoints(pt, dragOffset));
                measureDragSpeed(target);
            }
            unlockScreen();
        }
    }

    @Override
    public void touchUpAtPoint(final PointF pt, View v) {
        if (checkBackButtonUp(pt))
            return;

        if (status() == STATUS_AWAITING_CLICK && mediaIsPlaying) {
            long time = System.currentTimeMillis();
            if ((time - lastTouchTime) < 1000 &&
                    OB_Maths.PointDistance(pt, lastTouchPoint) < applyGraphicScale(TOUCH_TOLERANCE)) {
                setStatus(STATUS_BUSY);
                currentMediaTouch();
            }
        } else if (status() == STATUS_DRAGGING && target != null) {
            setStatus(STATUS_BUSY);
            final OBControl targ = target;
            target = null;
            if (iconsScrollMode)
                mediaThumbnailsGroup.setProperty("animate", true);
            long time = System.currentTimeMillis();
            if ((time - lastTouchTime) < 1000 &&
                    dragTravelDistance < applyGraphicScale(TOUCH_TOLERANCE)) {
                if (mediaIsPlaying) {
                    currentMediaTouch();
                } else if (iconsScrollMode) {
                    OBControl icon = null;//finger(-1,-1,(List<OBControl>)(Object)mediaIcons,pt);
                    for (OBControl con : mediaThumbnails) {
                        if (con.getWorldFrame().contains(pt.x, pt.y)) {
                            icon = con;
                            break;
                        }
                    }
                    if (icon != null) {
                        final OBGroup iconGroup = (OBGroup) icon;
                        if (iconsDeleteMode) {
                            if (finger(1, 1, Arrays.asList(iconGroup.objectDict.get("cross")), pt) != null) {
                                OBControl finalIcon = icon;
                                OBUtils.runOnOtherThread(() -> {
                                    stopDeleteMode();
                                    onMediaDeleteButtonClickEvent.onMediaReadyToDelete(mediaThumbnails.indexOf(finalIcon));
                                    setStatus(STATUS_AWAITING_CLICK);
                                });
                            } else {
                                if (targ != null)
                                    targ.enable();
                                setStatus(STATUS_AWAITING_CLICK);

                            }

                        } else {
                            setStatus(STATUS_BUSY);
                            setControlSpeed(targ, 0.0f, 0.0f);
                            stopFloatLoop();
                            onMediaThumbnailClickEvent.onMediaThumbnailClick(mediaThumbnails.indexOf(icon));
                        }
                    } else {
                        targ.enable();
                        setStatus(STATUS_AWAITING_CLICK);
                    }
                } else {
                    OBUtils.runOnOtherThread(() -> checkSectionButton(targ));
                }
            } else {
                if (mediaIsPlaying && currentMediaLayer != null && currentMediaLayer.propertyValue("scrollable_text") != null) {
                    OBUtils.runOnOtherThread(this::startCurrentTextMediaScroll);
                } else {
                    targ.setProperty("animate", true);
                    long statusT = setStatus(STATUS_AWAITING_CLICK);
                    if (iconsDeleteMode) {
                        postponeDeleteMode(statusT);
                    }
                }
            }
        }
    }

    private void checkActiveMedia(final PointF pt) {
        if (currentMediaLayer == null)
            return;

        setStatus(STATUS_BUSY);
        final OC_SectionController sectionController = this;
        OBUtils.runOnOtherThread(() -> {
            lastTouchTime = System.currentTimeMillis();
            lastTouchPoint = pt;
            dragTravelDistance = 0;
            iconsScrollMode = false;
            if (currentMediaLayer.propertyValue("scrollable_text") != null) {
                OBScrollingText scrollableControl = (OBScrollingText) currentMediaLayer.propertyValue("scrollable_text");
                if (scrollableControl.getWorldFrame().contains(pt.x, pt.y)) {
                    prepareForSpeedMeasure(scrollableControl);
                    OBMisc.prepareForDragging(scrollableControl, pt, sectionController);
                    setStatus(STATUS_DRAGGING);
                } else {
                    setStatus(STATUS_AWAITING_CLICK);
                }

            } else {
                setStatus(STATUS_AWAITING_CLICK);
            }
        });
    }

    private boolean checkBackButtonDown(PointF pt) {
        OBControl backButton = objectDict.get("button_back");
        if (finger(0, 1, Arrays.asList(backButton), pt) != null) {
            backButton.highlight();
            backButton.setProperty("activated", true);
            return true;

        }
        return false;

    }

    private boolean checkBackButtonUp(PointF pt) {
        OBControl backButton = objectDict.get("button_back");
        if (backButton.propertyValue("activated") != null &&
                (boolean) backButton.propertyValue("activated")) {
            backButton.lowlight();
            if (finger(0, 1, Arrays.asList(backButton), pt) != null) {
                playAudio(null);
                goBack();
                SessionController.getInstance().onBackButtonClicked(this,
                        OBMainViewController.MainViewController().topController());
                return true;

            } else {
                backButton.setProperty("activated", false);

            }

        }
        return false;

    }

    private void startMediaIconsDrag(PointF pt) {
        setStatus(STATUS_BUSY);
        OBControl icon = finger(-1, -1, (List<OBControl>) (Object) mediaThumbnails, pt);
        OBMisc.prepareForDragging(mediaThumbnailsGroup, pt, this);
        prepareForSpeedMeasure(mediaThumbnailsGroup);
        mediaThumbnailsGroup.setProperty("animate", false);
        mediaThumbnailsGroup.setZPosition(mediaThumbnailsGroup.zPosition() - 10);
        iconsScrollMode = true;
        lastTouchTime = System.currentTimeMillis();
        lastTouchPoint = OBMisc.copyPoint(mediaThumbnailsGroup.position());
        final long time = setStatus(STATUS_DRAGGING);
        if (!iconsDeleteMode && icon != null) {
            OBUtils.runOnOtherThreadDelayed(1.5f, () -> {
                if (time == statusTime &&
                        dragTravelDistance < applyGraphicScale(TOUCH_TOLERANCE)) {
                    stopIconShake();
                    startDeleteMode();
                    long statusT = setStatus(STATUS_AWAITING_CLICK);
                    postponeDeleteMode(statusT);
                }
            });
        }
    }

    private void startButtonDrag(PointF pt) {
        setStatus(STATUS_BUSY);
        if (iconsDeleteMode)
            stopDeleteMode();
        OBControl btn = finger(0, 0, (List<OBControl>) (Object) circleButtons, pt, true);
        if (btn != null) {
            setStatus(STATUS_BUSY);
            btn.setProperty("animate", false);
            OBMisc.prepareForDragging(btn, pt, this);
            iconsScrollMode = false;
            btn.setZPosition(btn.zPosition() - 10);
            prepareForSpeedMeasure(btn);
            lastTouchTime = System.currentTimeMillis();
            lastTouchPoint = OBMisc.copyPoint(btn.position());
            setStatus(STATUS_DRAGGING);
        } else {
            setStatus(STATUS_AWAITING_CLICK);
        }
    }

    private void currentMediaTouch() {
        if (currentMediaLayer == videoPlayer) {
            try {
                videoPlayer.stop();
                finishVideoPlaying(videoPlayer);
            } catch (Exception e) {
                MainActivity.log("Error stopping video: " + e.getMessage());
            }
        } else {
            animateMedia(currentMediaLayer, false);
            finishMediaPlaying();
        }
    }

    private void checkSectionButton(final OBControl targ) {
        //OBControl highlight = targ.objectDict.get("highlight");
        targ.highlight();
        stopFloatLoop();
        playAudio(null);
        OBUtils.runOnOtherThread(this::stopAllAudio);
        OBUtils.runOnMainThread(() -> {
            onCircleButtonClickEvent.onCircleButtonClick(circleButtons.indexOf(targ));
        });
    }

    private void startCurrentTextMediaScroll() throws Exception {
        long time = setStatus(STATUS_AWAITING_CLICK);
        OBScrollingText scrollableControl = (OBScrollingText) currentMediaLayer.propertyValue("scrollable_text");
        long currentTime, lastLoopTime;
        currentTime = lastLoopTime = System.currentTimeMillis();
        float scrollSpeed = (float) scrollableControl.propertyValue("speedy");
        while (time == statusTime && !_aborting && Math.abs(scrollSpeed) > applyGraphicScale(0.01f)) {
            currentTime = System.currentTimeMillis();
            float frameFrac = (currentTime - lastLoopTime) * 1.0f / (TICK_VALUE * 1000.0f);
            moveScrollableText(scrollableControl, frameFrac);
            lastLoopTime = currentTime;
            waitForSecs(0.001f);
        }
    }

    private void measureDragSpeed(OBControl con) {
        if (con == null)
            return;
        PointF currentLoc = OBMisc.copyPoint(con.position());
        long currentTime = System.currentTimeMillis();
        long lastTime = (long) con.propertyValue("last_action");
        if (currentTime == lastTime)
            return;
        float lastSpeedX = (float) con.propertyValue("speedx");
        float lastSpeedY = (float) con.propertyValue("speedy");
        PointF lastLoc = (PointF) con.propertyValue("last_drag");

        dragTravelDistance += OB_Maths.PointDistance(lastLoc, currentLoc);
        float ticks = (currentTime - lastTime) * 1.0f / (TICK_VALUE * 1000.0f);
        float speedX = 0.8f * ((currentLoc.x - lastLoc.x) / ticks) + 0.2f * lastSpeedX;
        float speedY = 0.8f * ((currentLoc.y - lastLoc.y) / ticks) + 0.2f * lastSpeedY;
        setControlSpeed(con, speedX, speedY);
        con.setProperty("last_drag", currentLoc);
        con.setProperty("last_action", currentTime);
    }

    private void measureDragSpeed(OBScrollingText con, PointF currentLoc) {
        if (con == null)
            return;

        long currentTime = System.currentTimeMillis();
        long lastTime = (long) con.propertyValue("last_action");
        if (currentTime == lastTime)
            return;
        float lastOffset = (float) con.propertyValue("last_offset");
        float currentOffset = con.yOffset();
        float lastSpeedY = (float) con.propertyValue("speedy");
        PointF lastLoc = (PointF) con.propertyValue("last_drag");

        dragTravelDistance += OB_Maths.PointDistance(lastLoc, currentLoc);
        float ticks = (currentTime - lastTime) * 1.0f / (TICK_VALUE * 1000.0f);
        float speedY = 0.8f * ((currentOffset - lastOffset) / ticks) + 0.2f * lastSpeedY;
        setControlSpeed(con, 0, speedY);
        con.setProperty("last_offset", con.yOffset());
        con.setProperty("last_drag", currentLoc);
        con.setProperty("last_action", currentTime);
    }

    private void prepareForSpeedMeasure(OBControl con) {
        con.setProperty("last_action", System.currentTimeMillis());
        con.setProperty("last_drag", OBMisc.copyPoint(con.position()));
        con.setProperty("speedx", 0.0f);
        con.setProperty("speedy", 0.0f);
        con.setProperty("collide", true);
    }

    private void prepareForSpeedMeasure(OBScrollingText con) {
        con.setProperty("last_action", System.currentTimeMillis());
        con.setProperty("last_drag", OBMisc.copyPoint(con.position()));
        con.setProperty("last_offset", con.yOffset());
        con.setProperty("speedx", 0.0f);
        con.setProperty("speedy", 0.0f);
        con.setProperty("collide", true);
    }

    private float randomBubbleSpeed() {
        float speed = 0.1f * MAX_SPEED + (float) OB_Maths.rndom() * MAX_SPEED * 0.9f;
        return applyGraphicScale((OB_Maths.randomInt(0, 1) * 2 - 1) * speed);
    }

    private float buttonRadius(OBControl button) {
        return (float) button.propertyValue("radius");
    }

    private float buttonCollisionRadius(OBControl button) {
        return (float) button.propertyValue("radius") * (1.0f - BUTTON_DEFORM_SCALE);
    }

    private float collisionDistanceButton(OBControl button, OBControl button2) {
        return buttonCollisionRadius(button) + buttonCollisionRadius(button2);
    }

    private void startFloatLoop(boolean reloadMoves) {
        prepareForSpeedMeasure(mediaThumbnailsGroup);
        animateFloat = true;
        lastFloatLoopTick = System.currentTimeMillis();
        OBAnimationGroup ag = new OBAnimationGroup();
        OBAnim anim = new OBAnimBlock() {
            @Override
            public void runAnimBlock(float frac) {
                if (animateFloat)
                    floatLoop();
            }
        };

        for (OBControl button : circleButtons) {
            button.setProperty("squish_time", System.currentTimeMillis());
            button.setProperty("squish_angle", (float) Math.toRadians(OB_Maths.randomInt(1, 360)));
            if (reloadMoves)
                setControlSpeed(button, randomBubbleSpeed(), randomBubbleSpeed());

        }
        ag.applyAnimations(Arrays.asList(anim), 100, false, OBAnim.ANIM_LINEAR, -1, null, this);
        registerAnimationGroup(ag, "floatloop");
    }

    private void stopFloatLoop() {
        animateFloat = false;
        deregisterAnimationGroupWithName("floatloop");
    }

    private void floatLoop() {
        long currentTime = System.currentTimeMillis();
        float frameFrac = (currentTime - lastFloatLoopTick) / (TICK_VALUE * 1000.0f);
        for (OBControl button : circleButtons) {
            if ((boolean) button.propertyValue("animate"))
                moveButtonBySpeed(button, frameFrac);
            checkButtonsForCollisions();

        }
        if ((boolean) mediaThumbnailsGroup.propertyValue("animate"))
            moveMediaIconsBySpeedFrac(frameFrac);
        if (iconsDeleteMode)
            animateIconsShake();
        lastFloatLoopTick = currentTime;
        if (_aborting || !animateFloat)
            deregisterAnimationGroupWithName("floatloop");

    }

    private void animateIconsShake() {
        float startAngle = (float) Math.toRadians(5);
        float endAngle = (float) Math.toRadians(-5);
        long shakeTime = 700;
        float frac = OB_Maths.clamp01(((System.currentTimeMillis() - iconShakeStartTime) % shakeTime) * 1.0f / shakeTime);
        float currentAngle = startAngle;
        float midFrac = 0;
        if (frac <= 0.5) {
            midFrac = OB_Maths.bezef(frac / 0.5f);
        } else {
            midFrac = 1 - OB_Maths.bezef(Math.abs(frac - 0.5f) / 0.5f);
        }
        currentAngle = startAngle + midFrac * (endAngle - startAngle);
        for (OBControl con : mediaThumbnails) {
            con.setRotation(currentAngle);
        }
    }

    private void checkButtonsForCollisions() {
        for (int i = 0; i < circleButtons.size(); i++) {
            OBControl button = circleButtons.get(i);
            if (!(boolean) button.propertyValue("collide"))
                continue;
            boolean precollided = false;
            for (int j = i + 1; j < circleButtons.size(); j++) {
                OBControl button2 = circleButtons.get(j);
                float dist = OB_Maths.PointDistance(button.position(), button2.position());
                float preCollisionDistance = buttonRadius(button) + buttonRadius(button2);
                if (dist < preCollisionDistance) {
                    float collisionDistance = collisionDistanceButton(button, button2);
                    precollided = true;
                    PointF n = OB_Maths.DiffPoints(button.position(), button2.position());
                    float angle = (float) Math.atan2(n.y, n.x);
                    float landFrac = OB_Maths.clamp01((preCollisionDistance - dist) * 1.0f / (preCollisionDistance - collisionDistance));
                    if (checkButtonSquish(button, button2))
                        buttonSquish(button, angle, landFrac);
                    if (checkButtonSquish(button2, button))
                        buttonSquish(button2, angle, landFrac);
                    if (dist < collisionDistance) {
                        PointF v1 = new PointF((float) button.propertyValue("speedx"), (float) button.propertyValue("speedy"));
                        PointF v2 = new PointF((float) button2.propertyValue("speedx"), (float) button2.propertyValue("speedy"));
                        float colTr = n.x * (v2.x - v1.x) + n.y * (v2.y - v1.y);
                        if (colTr <= 0) //if they are not on collision trajectory, no worries
                            continue;
                        if (n.x == 0 && n.y == 0) {
                            n = new PointF(randomBubbleSpeed(), randomBubbleSpeed());
                        } else {
                            n = OB_Maths.NormalisedVector(n);
                        }
                        float dot1 = OB_Maths.dot_product(v1, n);
                        float dot2 = OB_Maths.dot_product(v2, n);
                        PointF r1 = OB_Maths.AddPoints(OB_Maths.ScalarTimesPoint(dot2 - dot1, n), v1);
                        PointF r2 = OB_Maths.AddPoints(OB_Maths.ScalarTimesPoint(dot1 - dot2, n), v2);
                        if ((boolean) button.propertyValue("animate"))
                            setControlSpeed(button, r1.x, r1.y);
                        if ((boolean) button2.propertyValue("animate"))
                            setControlSpeed(button2, r2.x, r2.y);
                    }
                }
            }
        }
    }

    private boolean checkButtonSquish(OBControl button, OBControl button2) {
        if (button.propertyValue("nearest_control") == null) {
            button.setProperty("nearest_control", button2);
            return true;
        }
        OBControl prevNearestControl = (OBControl) button.propertyValue("nearest_control");
        if (prevNearestControl == button2) return true;
        float curDist = OB_Maths.PointDistance(button.position(), button2.position()) - collisionDistanceButton(button, button2);
        float prevDist = OB_Maths.PointDistance(button.position(), prevNearestControl.position()) - collisionDistanceButton(button, prevNearestControl);
        if (prevDist > curDist) {
            button.setProperty("nearest_control", button2);
            return true;
        }
        return false;
    }

    private boolean nearestButtonIsColliding(OBControl button) {
        OBControl nearestButton = (OBControl) button.propertyValue("nearest_control");
        if (nearestButton != null) {
            float curDist = OB_Maths.PointDistance(button.position(), nearestButton.position());
            return curDist <= (buttonRadius(button) + buttonRadius(nearestButton));

        }
        return false;
    }

    private void setControlSpeed(OBControl button, float speedX, float speedY) {
        float speedLimit = MAX_SPEED * 30;
        if (speedX > speedLimit)
            speedX = speedLimit;
        else if (speedX < -speedLimit)
            speedX = -speedLimit;
        if (speedY > speedLimit)
            speedY = speedLimit;
        else if (speedY < -speedLimit)
            speedY = -speedLimit;
        button.setProperty("speedx", speedX);
        button.setProperty("speedy", speedY);
    }

    private void moveButtonBySpeed(OBControl button, float frameFrac) {
        float speedX = (float) button.propertyValue("speedx");
        float speedY = (float) button.propertyValue("speedy");
        if (speedX == 0 && speedY == 0)
            return;
        PointF loc = OBMisc.copyPoint(button.position());
        loc.x += speedX * frameFrac;
        loc.y += speedY * frameFrac;
        float decay = (float) Math.pow(0.99f, frameFrac);
        if (Math.abs(speedX) > MAX_SPEED)
            speedX *= decay;
        if (Math.abs(speedY) > MAX_SPEED)
            speedY *= decay;
        setControlSpeed(button, speedX, speedY);
        setButtonLoc(button, loc, (boolean) button.propertyValue("collide"));
    }

    private void moveMediaIconsBySpeedFrac(float frameFrac) {
        if (mediaThumbnailsGroup.propertyValue("speedx") == null)
            mediaThumbnailsGroup.setProperty("speedx", 0.0f);
        float speedX = (float) mediaThumbnailsGroup.propertyValue("speedx");
        if (speedX == 0)
            return;
        PointF loc = OBMisc.copyPoint(mediaThumbnailsGroup.position());
        loc.x += speedX * frameFrac;
        float decay = (float) Math.pow(0.99f, frameFrac);
        if (Math.abs(speedX) > MAX_SPEED * 0.1)
            speedX *= decay;
        else
            speedX = 0;
        if (!setMediaIconsGroupLoc(loc)) {
            setControlSpeed(mediaThumbnailsGroup, 0.0f, 0.0f);
        } else {
            setControlSpeed(mediaThumbnailsGroup, speedX, 0.0f);
        }
    }

    private boolean setMediaIconsGroupLoc(PointF loc) {
        if (mediaThumbnailsGroup.width() < scrollHitBox.width())
            return true;
        loc.y = mediaThumbnailsGroup.position().y;
        mediaThumbnailsGroup.setPosition(loc);
        float limitLeft = objectDict.get("bottom_bar_gradient_left").right();
        float limitRight = objectDict.get("bottom_bar_gradient_right").left();
        if (mediaThumbnailsGroup.left() > limitLeft) {
            mediaThumbnailsGroup.setLeft(limitLeft);
            return false;

        } else if (mediaThumbnailsGroup.right() < limitRight) {
            mediaThumbnailsGroup.setRight(limitRight);
            return false;
        }
        return true;
    }

    private void setButtonLoc(OBControl button, PointF loc) {
        setButtonLoc(button, loc, true);
    }

    private boolean setButtonLoc(OBControl button, PointF loc, boolean collide) {
        boolean didCollide = false;
        float speedX = (float) button.propertyValue("speedx");
        float speedY = (float) button.propertyValue("speedy");
        button.setPosition(loc);
        float radius = buttonRadius(button);
        float collisionRadius = buttonCollisionRadius(button);
        float extraLimitDistance = (radius - collisionRadius);
        if (collide) {
            if (loc.x - radius < leftLimit) {
                didCollide = true;
                buttonSquish(button, 0, OB_Maths.clamp01(OB_Maths.clamp01((leftLimit - (loc.x - radius)) / extraLimitDistance)));
                if ((loc.x - collisionRadius) < leftLimit) {
                    if (collide)
                        loc.x = collisionRadius;
                    button.setPosition(loc);
                    button.setProperty("speedx", Math.abs(speedX));
                }
            }
            if (loc.x + radius > rightLimit) {
                didCollide = true;
                buttonSquish(button, 0, OB_Maths.clamp01(((loc.x + radius) - rightLimit) / extraLimitDistance));
                if ((loc.x + collisionRadius) > rightLimit) {
                    loc.x = rightLimit - collisionRadius;
                    button.setPosition(loc);
                    button.setProperty("speedx", -Math.abs(speedX));
                }
            }
            if (loc.y - radius < topLimit) {
                didCollide = true;
                buttonSquish(button, (float) Math.PI * 0.5f, OB_Maths.clamp01((topLimit - (loc.y - radius)) / extraLimitDistance));
                if ((loc.y - collisionRadius) < topLimit) {
                    loc.y = collisionRadius;
                    button.setPosition(loc);
                    button.setProperty("speedy", Math.abs(speedY));
                }
            }
            if (loc.y + radius > bottomLimit) {
                didCollide = true;
                buttonSquish(button, (float) Math.PI * 0.5f, OB_Maths.clamp01(((loc.y + radius) - bottomLimit) / extraLimitDistance));
                if ((loc.y + collisionRadius) > bottomLimit) {
                    loc.y = bottomLimit - collisionRadius;
                    button.setPosition(loc);
                    button.setProperty("speedy", -Math.abs(speedY));
                }
            }
            if (!didCollide && !nearestButtonIsColliding(button))
                buttonSquish(button, 0, 0);
        }
        return didCollide;
    }

    private void buttonSquish(OBControl button, float angle, float frac) {
        if (button.propertyValue("squish_frac") != null) {
            if ((float) button.propertyValue("squish_frac") == frac && (float) button.propertyValue("squish_angle") == angle)
                return;
        }
        button.setProperty("squish_frac", frac);
        button.setProperty("squish_angle", angle);
        android.opengl.Matrix.setIdentityM(button.multiplyMatrix, 0);
        android.opengl.Matrix.rotateM(button.multiplyMatrix, 0, (float) Math.toDegrees(angle), 0, 0, 1);
        android.opengl.Matrix.scaleM(button.multiplyMatrix, 0, 1.0f * (1.0f - (BUTTON_DEFORM_SCALE * frac)), 1, 1);
        android.opengl.Matrix.rotateM(button.multiplyMatrix, 0, (float) Math.toDegrees(-angle), 0, 0, 1);
    }

    private void startDeleteMode() {
        OBControl targ = target;
        target = null;
        if (targ != null)
            targ.enable();
        startIconShake();
        iconsDeleteMode = true;
    }

    private void stopDeleteMode() {
        iconsDeleteMode = false;
        stopIconShake();
    }

    private void postponeDeleteMode(final long time) {
        OBUtils.runOnOtherThreadDelayed(5, () -> {
            if (time == statusTime && iconsDeleteMode) {
                setStatus(STATUS_BUSY);
                target = null;
                stopDeleteMode();
                setStatus(STATUS_AWAITING_CLICK);
            }
        });
    }

    private void startIconShake() {
        lockScreen();
        for (OBGroup icon : mediaThumbnails) {
            icon.objectDict.get("cross").show();
        }
        unlockScreen();
        iconShakeStartTime = System.currentTimeMillis();
    }

    private void stopIconShake() {
        lockScreen();
        for (OBGroup icon : mediaThumbnails) {
            icon.objectDict.get("cross").hide();
            icon.setRotation(0);
        }
        unlockScreen();
    }

    private void loadVideoForMedia(Map<String, String> parameters, OBControl thumbnail) {
        if (videoPlayer == null) {
            videoPlayer = new OBVideoPlayer(this.boundsf(), this, false, false);
            attachControl(videoPlayer);
            videoPlayer.setZPosition(100);
        }
        videoPlayer.setDisplayMirrored(Boolean.parseBoolean(parameters.get("mirrored")));
        RectF videoIconFrame = thumbnail.getWorldFrame();
        float targetScale = videoIconFrame.height() / videoPlayer.height();
        PointF videoIconLoc = thumbnail.getWorldPosition();
        String videoFilePath = PlayZoneMediaUtils.pathToMedia(parameters.get("video"));

        AssetFileDescriptor afd = OBUtils.getAssetFileDescriptorForPath(videoFilePath);
        videoPlayer.setPosition(videoIconLoc);
        videoPlayer.setScale(targetScale);

        videoPlayer.setProperty("parent_icon", thumbnail);
        videoPlayer.prepareForPlaying(afd, 0, () -> OBUtils.runOnOtherThread(() -> {
            videoPlayer.show();
            animateMedia(videoPlayer, true);
            currentMediaLayer = videoPlayer;
            OBUtils.runOnMainThread(() -> videoPlayer.start(() -> OBUtils.runOnOtherThread(() -> finishVideoPlaying(videoPlayer))));
        }));


    }

    private void finishVideoPlaying(OBVideoPlayer videoPlayer) {
        setStatus(STATUS_BUSY);
        animateMedia(videoPlayer, false);
        videoPlayer.setScale(1);
        finishMediaPlaying();
    }

    private void finishMediaPlaying() {
        OBUtils.runOnOtherThread(() -> {

            if (currentMediaLayer.propertyValue("delete_after") != null &&
                    (boolean) currentMediaLayer.propertyValue("delete_after"))
                detachControl(currentMediaLayer);
            currentMediaLayer = null;
            mediaIsPlaying = false;
            startFloatLoop(false);
            setStatus(STATUS_AWAITING_CLICK);
        });
    }

    private void animateMedia(OBControl mediaLayer, boolean zoomIn) {
        mediaLayer.show();

        if (mediaLayer.propertyValue("skip_texturise") == null)
            mediaLayer.setShouldTexturise(true);
        OBControl icon = (OBControl) mediaLayer.propertyValue("parent_icon");
        float zoomScale = mediaLayer.propertyValue("target_scale") != null ? (float) mediaLayer.propertyValue("target_scale") : 1;
        float targetScale = zoomIn ? zoomScale : icon.height() / (mediaLayer.height() / zoomScale);
        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.scaleAnim(targetScale, mediaLayer),
                OBAnim.moveAnim(zoomIn ? OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()) : icon.getWorldPosition(), mediaLayer))
                , 0.3, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        if (zoomIn) {
            mediaLayer.invalidate();
            if (mediaLayer.propertyValue("skip_texturise") == null)
                mediaLayer.setShouldTexturise(false);
        } else {
            mediaLayer.hide();
        }
    }

    private boolean setScrollableTextBoxOffset(OBScrollingText scrollingText, float offset) {
        if (offset == 0)
            return true;

        boolean endReached = false;

        float scrollTopLimit = 0;
        float scrollBottomLimit = (float) scrollingText.propertyValue("bottom_offset");

        if (scrollBottomLimit > -scrollingText.height())
            return true;

        lockScreen();
        if (offset < scrollBottomLimit) {
            endReached = true;
            scrollingText.setYOffset(scrollBottomLimit);
        } else if (offset > scrollTopLimit) {
            endReached = true;
            scrollingText.setYOffset(scrollTopLimit);
        } else {
            scrollingText.setYOffset(offset);
        }
        unlockScreen();
        return endReached;
    }

    private void moveScrollableText(OBScrollingText scrollable, float frameFrac) {
        float speedY = (float) scrollable.propertyValue("speedy");
        float offsetY = scrollable.yOffset();
        offsetY += speedY * frameFrac;
        float decay = (float) Math.pow(0.99f, frameFrac);
        if (Math.abs(speedY) > applyGraphicScale(0.01f))
            speedY *= decay;
        else
            speedY = 0;
        if (setScrollableTextBoxOffset(scrollable, offsetY)) {
            setControlSpeed(scrollable, 0.0f, 0.0f);
        } else {
            setControlSpeed(scrollable, 0.0f, speedY);
        }
    }

    private void refreshMediaIconsFrame() {
        RectF frame = mediaThumbnailsGroup.members.get(0).getWorldFrame();
        for (int i = 1; i < mediaThumbnailsGroup.members.size(); i++)
            if (!mediaThumbnailsGroup.members.get(i).hidden())
                frame.union(mediaThumbnailsGroup.members.get(i).getWorldFrame());
        mediaThumbnailsGroup.setFrame(frame);
    }

    private void doButtonDemo(List<String> audio, long time) throws Exception {
        OBControl backButton = objectDict.get("button_back");
        if (MainViewController().topController() != this)
            return;
        playAudio(audio.get(0));
        for (int i = 0; i < 3; i++) {
            if (statusChanged(time))
                break;
            backButton.highlight();
            waitForSecs(0.3f);
            if (statusChanged(time))
                break;
            backButton.lowlight();
            waitForSecs(0.3f);
        }
        if (!statusChanged(time))
            waitAudio();
        backButton.lowlight();
        if (statusChanged(time))
            return;
        playAudio(audio.get(1));
        waitAudio();
    }

    private void setupBoxMask() {
        OBGroup box = (OBGroup) objectDict.get("box");

        OBControl maskFrame = box.objectDict.get("mask_frame");
        RectF maskRect = maskFrame.getWorldFrame();
        OBControl mask = new OBControl();
        mask.setFrame(maskRect);
        mask.setBackgroundColor(Color.WHITE);
        mask.texturise(false, this);
        PointF centrePoint = maskFrame.getWorldPosition();
        lockScreen();
        for (OBControl menuButton : circleButtons) {
            attachControl(menuButton);
            menuButton.hide();
            menuButton.setPosition(centrePoint);
            menuButton.setReversedScreenMaskControl(mask);
        }
        box.show();
        unlockScreen();
    }

    ////////////////////// DEMOS //////////////////////////////

    @Override
    public void intro(String presenterName) {
        OBUtils.runOnOtherThread(() -> {
            try {
                viewLock.lock();

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                boolean firstEnter = OBUtils.getBooleanValue(parameters.get("first"));
                String scene = firstEnter ? "playzone_1" : "playzone_default";
                scene = presenterPrefix + scene;

                final OBGroup box = (OBGroup) objectDict.get("box");
                box.setZPosition(9);
                List<OBAnim> cloudAnim = new ArrayList<>();
                for (OBControl cloud : filterControls("cloud_.*")) {
                    PointF loc = OBMisc.copyPoint(cloud.position());
                    int repos = Integer.parseInt((String) cloud.attributes().get("repos"));

                    if (repos == 1) {
                        cloud.setLeft(bounds().width());
                    } else {
                        cloud.setRight(0);
                    }
                    cloudAnim.add(OBAnim.moveAnim(loc, cloud));
                    cloud.show();
                }
                cloudAnim.add(OBAnim.scaleAnim(box.scale() * 2.0f, box));
                cloudAnim.add(OBAnim.propertyAnim("bottom", this.bounds().height(), box));

                OBAnimationGroup.runAnims(cloudAnim, 1, true, OBAnim
                        .ANIM_EASE_IN_EASE_OUT, this);
                playAudioQueued((List<Object>) (Object) getAudioForScene(scene, "DEMO"), true);

                playSfxAudio("lid_open", false);
                animateFrames(OBUtils.getFramesList("lid_", 0, 4),
                        0.05f, box);
                waitSFX();
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.opacityAnim(1, box.objectDict.get("glow")))
                        , 0.2, true, OBAnim.ANIM_LINEAR,
                        this);
                setupBoxMask();
                for (OBControl menuButton : circleButtons) {
                    menuButton.setScale(0.15f);
                    menuButton.setProperty("animate", false);
                    menuButton.show();
                    menuButton.setProperty("collide", false);
                }
                startFloatLoop(false);
                playAudio("pop_combined");
                for (int i = 0; i < circleButtons.size(); i++) {
                    final OBControl menuButton = circleButtons.get(i);
                    float currentAngle = -125.0f + (90.0f / circleButtons
                            .size()) * i;
                    setControlSpeed(menuButton, applyGraphicScale(5) * (float) Math.cos((float) Math.toRadians(currentAngle)),
                            applyGraphicScale(5) * (float) Math.sin((float) Math.toRadians(currentAngle)));
                    menuButton.setProperty("animate", true);
                    OBAnimationGroup.runAnims(Arrays.asList(OBAnim.scaleAnim((float) menuButton.propertyValue("start_scale"), menuButton)),
                            0.5, false,
                            OBAnim.ANIM_EASE_IN, () -> menuButton.setProperty("collide", true), this);
                    waitForSecs(0.2f);
                }

                waitForSecs(0.5f);
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.opacityAnim(0, box.objectDict.get("glow")))
                        , 0.2, true, OBAnim.ANIM_LINEAR, this);
                animateFrames(OBUtils.getFramesList("lid_", 4, 0), 0.05f, box);

                waitForSecs(0.3f);
                boolean animateMediaIcons = mediaThumbnails.size() > 0;
                PointF loc = OBMisc.copyPoint(mediaThumbnailsGroup.position());

                if (animateMediaIcons) {
                    PointF loc2 = OBMisc.copyPoint(mediaThumbnailsGroup.position());
                    loc2.x += objectDict.get("media_bg").width();
                    mediaThumbnailsGroup.setPosition(loc2);

                }
                List<OBAnim> anims = new ArrayList<>();
                lockScreen();
                for (OBControl con : filterControls("bottom_bar.*")) {
                    con.setOpacity(0);
                    con.show();
                    anims.add(OBAnim.opacityAnim(1, con));
                }
                showControls("bottom_bar.*");
                if (animateMediaIcons) {
                    for (OBControl icon : mediaThumbnails) {
                        icon.setOpacity(0);
                        anims.add(OBAnim.opacityAnim(1, icon));
                    }
                    mediaThumbnailsGroup.show();
                    anims.add(OBAnim.moveAnim(loc, mediaThumbnailsGroup));
                }

                unlockScreen();
                anims.add(OBAnim.opacityAnim(0, box));
                anims.add(OBAnim.propertyAnim("top", bounds().height(), box));

                waitForSecs(0.3f);
                OBAnimationGroup.runAnims(anims, 0.5
                        , true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);

                box.hide();
                boxTouchMode = false;

                long time = setStatus(STATUS_AWAITING_CLICK);
                List<String> audio = getAudioForScene(scene, "PROMPT");
                doButtonDemo(audio, time);

                viewLock.unlock();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    ////////////////////// CIRCLE BUTTONS /////////////////////

    @Override
    public void createCircleButtons(List<String> iconPaths) {
        for (String iconPath : iconPaths) {
            OBImage icon = null;
            if (iconPath != null)
                icon = OBImageManager.sharedImageManager().imageForPath(iconPath);
            if (icon == null) {
                icon = OBImageManager.sharedImageManager().imageForPath(
                        "masterlists/playzone_fa/icons/icon_trace.png");
            }

            DisplayMetrics displayMetrics = new DisplayMetrics();
            MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int height = displayMetrics.heightPixels;
            int width = displayMetrics.widthPixels;

            float x = 20f;

            circleButtons.add(icon);
            icon.setWidth((float) Math.sqrt(width*height/x));
            icon.setHeight((float) Math.sqrt(width*height/x));
            prepareForSpeedMeasure(icon);
            icon.setProperty("start_scale", icon.scale());
            icon.setProperty("radius", icon.width() * 0.5f);
            icon.setProperty("animate", true);
            icon.setZPosition(10);
        }
    }

    @Override
    public void setOnCircleButtonClickEventListener(OnCircleButtonClickEvent action) {
        onCircleButtonClickEvent = action;
    }

    private void resetCircleButtonStatus() {
        for (OBImage btn : circleButtons) {
            btn.setProperty("animate", true);
        }
        startFloatLoop(true);
        for (OBImage button : circleButtons) {
            button.lowlight();
        }
        setStatus(STATUS_AWAITING_CLICK);
    }

    ////////////////////// MEDIA //////////////////////////////

    @Override
    public void animateMediaThumbnailOn(String thumbnailFileName, int borderColor) {
        OBUtils.runOnOtherThread(() -> {
            viewLock.lock();

            lockScreen();
            List<String> thumbnails = new ArrayList<>();
            List<Integer> borderColors = new ArrayList<>();
            mediaThumbnails.add(0, createMediaThumbnail(thumbnailFileName, borderColor));
            for (int i = 0; i < mediaThumbnails.size(); i++) {
                thumbnails.add(mediaThumbnails.get(i).propertyValue("thumbnailFileName").toString());
                borderColors.add((int) mediaThumbnails.get(i).propertyValue("borderColor"));
            }
            PointF lastPosition = mediaThumbnailsGroup.position();
            loadMediaThumbnails(thumbnails, borderColors);
            if (lastPosition.x != 0.0f && lastPosition.y != 0.0f)
                mediaThumbnailsGroup.setPosition(lastPosition);
            mediaThumbnailsGroup.show();
            mediaThumbnails.get(0).hide();
            unlockScreen();

            if (mediaThumbnails.size() > 0) {
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.propertyAnim("left",
                        objectDict.get("bottom_bar_gradient_left").right(), mediaThumbnailsGroup)),
                        0.5, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
            }
            OBGroup newIcon = createMediaThumbnail(thumbnailFileName, borderColor);
            newIcon.setPosition(OB_Maths.locationForRect(0.5f, 0.5f, this.bounds()));
            newIcon.setScale(1.5f);
            newIcon.setZPosition(100);
            newIcon.setLeft(bounds().width());
            attachControl(newIcon);
            OBControl vidFrame = mediaThumbnails.get(0);
            float distance = OB_Maths.PointDistance(newIcon.position(), vidFrame.getWorldPosition());
            Path bezPath = OBUtils.SimplePath(newIcon.position(), vidFrame.getWorldPosition(), distance / 5);

            OBAnimationGroup.runAnims(Arrays.asList(OBAnim.pathMoveAnim(newIcon, bezPath, false, 0),
                    OBAnim.scaleAnim(1f, newIcon),
                    OBAnim.rotationAnim((float) Math.toRadians(-360), newIcon)), 1.2, true, OBAnim.ANIM_EASE_IN, this);
            vidFrame.show();
            detachControl(newIcon);

            resetCircleButtonStatus();

            viewLock.unlock();
        });
    }

    @Override
    public void loadMediaThumbnails(List<String> thumbnails, List<Integer> borderColors) {
        if (mediaThumbnailsGroup != null) {
            detachControl(mediaThumbnailsGroup);
        }
        mediaThumbnails.clear();
        OBControl mrect = objectDict.get("media_bg");
        for (int i = 0; i < thumbnails.size(); i++) {
            String thumbnailFileName = thumbnails.get(i);
            int borderColor = borderColors.get(new Random().nextInt(borderColors.size()));

            OBGroup icon = createMediaThumbnail(thumbnailFileName, borderColor);
            icon.setPosition(OB_Maths.locationForRect(0.5f, 0.5f, objectDict.get("bottom_bar").frame()));
            icon.setLeft(objectDict.get("bottom_bar_gradient_left").right() + mrect.width() * 1.2f * i);
            mediaThumbnails.add(icon);
        }
        mediaThumbnailsGroup = new OBGroup((List<OBControl>) (Object) mediaThumbnails);
        setMediaIconsGroupLoc(OB_Maths.locationForRect(0.5f, 0.5f, objectDict.get("bottom_bar").frame()));
        mediaThumbnailsGroup.hide();
        attachControl(mediaThumbnailsGroup);
        mediaThumbnailsGroup.setProperty("animate", true);
        mediaThumbnailsGroup.setShouldTexturise(false);
        mediaThumbnailsGroup.setZPosition(30);
    }

    @Override
    public void playMedia(int typeId, Map<String, String> parameters, int thumbnailIndex) {
        OBUtils.runOnOtherThread(() -> {
            OBGroup thumbnail = mediaThumbnails.get(thumbnailIndex);
            if (typeId == PlayZoneMediaUtils.MEDIA_VIDEO) {
                loadVideoForMedia(parameters, thumbnail);
                mediaIsPlaying = true;
                setStatus(STATUS_AWAITING_CLICK);
            } else if (typeId == PlayZoneMediaUtils.MEDIA_TEXT) {
                OBUtils.runOnMainThread(
                        () -> {
                            if (parameters.containsKey("theme") && parameters.containsKey("text")) {
                                String params = "typewrite/readonly=true";
                                params += "/theme=" + parameters.get("theme");
                                params += "/text=" + parameters.get("text");
                                MainViewController().pushViewController(OC_PlayZoneTypewrite.class,
                                        true, true, params, false, true,
                                        new RectF(thumbnail.getWorldFrame()));
                            } else {
                                setStatus(STATUS_AWAITING_CLICK);
                            }
                        }
                );

            } else if (typeId == PlayZoneMediaUtils.MEDIA_DOODLE) {
                OBUtils.runOnMainThread(
                        () -> {
                            if (parameters.containsKey("theme") && parameters.containsKey("doodle")) {
                                String params = "doodle/readonly=true";
                                params += "/theme=" + parameters.get("theme");
                                params += "/doodle=" + parameters.get("doodle");
                                MainViewController().pushViewController(OC_Doodle.class,
                                        true, true, params, false, true,
                                        new RectF(thumbnail.getWorldFrame()));

                            } else {
                                setStatus(STATUS_AWAITING_CLICK);
                            }
                        }
                );
            }
        });
    }

    @Override
    public void setOnMediaThumbnailClickEventListener(OnMediaThumbnailClickEvent action) {
        onMediaThumbnailClickEvent = action;
    }

    @Override
    public void deleteMediaThumbnail(int thumbnailIndex) {
        OBGroup thumbnail = mediaThumbnails.get(thumbnailIndex);
        OBAnimationGroup.runAnims(Arrays.asList(OBAnim.rotationAnim((float) Math.toRadians(-360), thumbnail),
                OBAnim.scaleAnim(0f, thumbnail))
                , 0.3, true, OBAnim.ANIM_EASE_IN, this);
        thumbnail.hide();
        if (mediaThumbnails.size() > 1 && mediaThumbnails.get(mediaThumbnails.size() - 1) != thumbnail) {
            int index = mediaThumbnails.indexOf(thumbnail);
            OBControl nextIcon = mediaThumbnails.get(index + 1);
            List<OBGroup> icons = mediaThumbnails.subList(index + 2, mediaThumbnails.size());
            OBMisc.moveControlWithAttached(nextIcon, (List<OBControl>) (Object) icons, thumbnail.position(), 0.3f, OBAnim.ANIM_EASE_IN_EASE_OUT, this);

        }
        mediaThumbnails.remove(thumbnail);
        if (mediaThumbnails.size() != 0) {
            refreshMediaIconsFrame();
        } else {
            mediaThumbnailsGroup.hide();
        }
        float limitLeft = objectDict.get("bottom_bar_gradient_left").right();
        float limitRight = objectDict.get("bottom_bar_gradient_right").left();
        if (mediaThumbnailsGroup.left() >= limitLeft) {
            OBAnimationGroup.runAnims(Arrays.asList(OBAnim.propertyAnim("left", limitLeft, mediaThumbnailsGroup))
                    , 0.3, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        } else if (mediaThumbnailsGroup.right() < limitRight) {
            OBAnimationGroup.runAnims(Arrays.asList(OBAnim.propertyAnim("right", limitRight, mediaThumbnailsGroup))
                    , 0.3, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
        }
    }

    @Override
    public void setOnMediaDeleteButtonClickEventListener(OnMediaDeleteButtonClickEvent action) {
        onMediaDeleteButtonClickEvent = action;
    }

    private OBGroup createMediaThumbnail(String thumbnailFileName, int borderColor) {
        OBControl mrect = objectDict.get("media_rect").copy();
        OBControl mbg = objectDict.get("media_bg").copy();
        OBControl grad1 = objectDict.get("media_gradient_top").copy();
        OBControl grad2 = objectDict.get("media_gradient_bottom").copy();
        grad1.show();
        grad2.show();
        mrect.show();
        mbg.show();
        mbg.setZPosition(0.5f);

        OBControl thumbnail = OBImageManager.sharedImageManager().imageForPath(
                PlayZoneMediaUtils.pathToMedia(thumbnailFileName));
        mbg.setFillColor(borderColor);

        mrect.setPosition(thumbnail.position());
        mrect.setZPosition(1);
        thumbnail.setZPosition(2);
        OBMisc.scaleControlToControl(thumbnail, mrect, true);
        OBControl crossCopy = objectDict.get("media_delete_cross").copy();
        crossCopy.hide();
        grad1.setZPosition(4);
        grad2.setZPosition(4);
        grad1.setPosition(mrect.position());
        grad1.setTop(mrect.top());
        grad2.setPosition(mrect.position());
        grad2.setBottom(mrect.bottom());
        OBGroup frameGroup = new OBGroup(Arrays.asList(thumbnail, grad1, grad2));
        RectF rect = new RectF(frameGroup.bounds());
        rect.inset((frameGroup.bounds.width() - mrect.bounds.width()) / 2.0f, (frameGroup.bounds.height() - mrect.bounds.height()) / 2.0f);
        frameGroup.setBounds(rect);
        frameGroup.setMasksToBounds(true);
        frameGroup.setZPosition(2);
        PointF loc = frameGroup.position();
        mbg.setPosition(loc.x + frameGroup.bounds().left, loc.y + frameGroup.bounds().top);
        crossCopy.setRight(frameGroup.right());
        crossCopy.setTop(frameGroup.top());
        OBGroup iconGroup = new OBGroup(Arrays.asList(mbg, frameGroup, crossCopy));
        crossCopy.setZPosition(10);
        iconGroup.objectDict.put("cross", crossCopy);
        iconGroup.setProperty("thumbnailFileName", thumbnailFileName);
        iconGroup.setProperty("borderColor", borderColor);
        return iconGroup;
    }
}
