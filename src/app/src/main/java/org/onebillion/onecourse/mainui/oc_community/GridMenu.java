package org.onebillion.onecourse.mainui.oc_community;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.ArrayMap;
import android.util.DisplayMetrics;
import android.view.View;

import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.controls.OBGroup;
import org.onebillion.onecourse.controls.OBImage;
import org.onebillion.onecourse.controls.OBLabel;
import org.onebillion.onecourse.controls.OBPath;
import org.onebillion.onecourse.controls.OBPresenter;
import org.onebillion.onecourse.mainui.MainActivity;
import org.onebillion.onecourse.mainui.OC_Menu;
import org.onebillion.onecourse.savadd.KCIS_ConfigManager;
import org.onebillion.onecourse.utils.OBAnim;
import org.onebillion.onecourse.utils.OBAnimBlock;
import org.onebillion.onecourse.utils.OBAnimationGroup;
import org.onebillion.onecourse.utils.OBImageManager;
import org.onebillion.onecourse.utils.OBMisc;
import org.onebillion.onecourse.utils.OBUtils;
import org.onebillion.onecourse.utils.OB_Maths;
import org.onebillion.onecourse.utils.OB_MutFloat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.onebillion.onecourse.controls.OBControl.LCC_DISABLED;

public class GridMenu extends OC_Menu implements IGridMenu {
    public static String ClassName = "GridMenu";
    private final ArrayList<OBGroup> stars = new ArrayList<>();
    private final ArrayList<OBGroup> smallIcons = new ArrayList<>();
    private OBGroup rectBar = new OBGroup();
    private int gridRowCount;
    private int gridColumnCount;
    private OBLabel bottomRightLabel;
    private OBPresenter presenter;
    private final ReentrantLock presenterLock = new ReentrantLock();
    private OBControl nextGridButton;
    private OBControl previousGridButton;
    private OnSmallIconClickEvent onSmallIconClickEvent;
    private OnPlayZoneBoxClickEvent onPlayZoneBoxClickEvent;
    private OnNextGridButtonClickEvent onNextGridButtonClickEvent;
    private OnPreviousGridButtonClickEvent onPreviousGridButtonClickEvent;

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

        // bottom right label
        bottomRightLabel = new OBLabel("88888888888888888888", OBUtils.standardTypeFace(),
                applyGraphicScale(30));
        bottomRightLabel.show();
        bottomRightLabel.setString("---");
        bottomRightLabel.setPosition(OB_Maths.locationForRect(0.97f, 0.9f, this.bounds()));
        bottomRightLabel.setRight(this.bounds().width() - applyGraphicScale(10));
        bottomRightLabel.setColour(Color.BLACK);
        attachControl(bottomRightLabel);

        // presenter
        presenter = OBPresenter.characterWithGroup((OBGroup) objectDict.get("presenter"));
        presenter.control.setZPosition(200);
        presenter.control.setProperty("start_loc", OBMisc.copyPoint(presenter.control.position()));
        presenter.faceFront();
        presenter.control.setRight(0);
        presenter.control.setProperty("end_loc", OBMisc.copyPoint(presenter.control.position()));

        // playzone box
        OBGroup box = (OBGroup) objectDict.get("box");
        box.setScale(applyGraphicScale(0.9f));
        OBControl lidOverlay = box.objectDict.get("lid_glow_overlay");
        lidOverlay.setProperty("start_height", lidOverlay.height());
        lidOverlay.setProperty("start_top", lidOverlay.top());

        // grid buttons
        nextGridButton = OBUtils.buttonFromSVGName("next");
        nextGridButton.setBottom(bounds().bottom);
        nextGridButton.setLeft(
                MainViewController().bounds().width() / 2.0f + box.width() / 2);
        previousGridButton = OBUtils.buttonFromSVGName("prev");
        previousGridButton.setBottom(bounds().bottom);
        previousGridButton.setRight(
                MainViewController().bounds().width() / 2.0f - box.width() / 2);
    }

    @Override
    public void viewWillAppear(Boolean animated) {
        super.viewWillAppear(animated);
        if (objectDict.get("box_overlay") != null)
            objectDict.get("box_overlay").hide();
        if (objectDict.get("box") != null)
            stopBoxGlowAnimate();
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(GridMenu.ClassName, appCode,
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
        final OBControl smallButton = finger(0, 1,
                (List<OBControl>) (Object) smallIcons, pt);
        if (smallButton != null) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                stopBoxGlowAnimate();
                checkSmallButton((OBGroup) smallButton);
            });
        } else if (finger(0, 1, Arrays.asList(objectDict.get("box")), pt) != null &&
                objectDict.get("box").state != LCC_DISABLED) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                stopBoxGlowAnimate();
                onPlayZoneBoxClickEvent.onPlayZoneBoxClick();
            });
        } else if (finger(0, 1, Arrays.asList(nextGridButton), pt) != null &&
                nextGridButton.state != LCC_DISABLED) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                stopBoxGlowAnimate();
                onNextGridButtonClickEvent.onNextGridButtonClick();
            });
        } else if (finger(0, 1, Arrays.asList(previousGridButton), pt) != null &&
                previousGridButton.state != LCC_DISABLED) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(() -> {
                playAudio(null);
                stopBoxGlowAnimate();
                onPreviousGridButtonClickEvent.onPreviousGridButtonClick();
            });
        }
    }

    private void checkSmallButton(OBGroup button) {
        final OBControl icon = button.objectDict.get("icon");
        icon.setHighlightColour(Color.argb(100, 0, 0, 0));
        onSmallIconClickEvent.onSmallIconClick();
    }

    private void stopBoxGlowAnimate() {
        deregisterAnimationGroupWithName("glowAnim.*");
        OBGroup box = (OBGroup) objectDict.get("box");
        lockScreen();
        OBControl lidOverlay = box.objectDict.get("lid_glow_overlay");
        OBControl lid0 = box.objectDict.get("lid_0");
        lidOverlay.setHeight((float) lidOverlay.propertyValue("start_height"));
        lidOverlay.setTop((float) lidOverlay.propertyValue("start_top"));
        lid0.show();
        box.setRotation(0);
        box.objectDict.get("lid_glow_group").hide();
        for (OBControl gemControl : box.filterMembers("gem_.*")) {
            OBGroup gemGroup = (OBGroup) gemControl;
            for (OBControl cont : gemGroup.filterMembers("glow.*")) {
                cont.setOpacity(0);
            }
        }
        unlockScreen();
    }

    private void setObjectShadow(OBControl obj, OBControl shadow) {
        obj.setShadow(shadow.getShadowRadius(), shadow.getShadowOpacity(), shadow.getShadowOffsetX(), shadow.getShadowOffsetY(), shadow.getShadowColour());
    }

    private void walkPresenterIn(PointF pt) {
        if (Math.abs(pt.x - presenter.control.position().x) < applyGraphicScale(10))
            return;
        if (presenter.control.hidden) {
            presenter.control.setPosition((PointF) presenter.control.propertyValue("end_loc"));
            presenter.control.show();
        }
        presenter.walk(pt);
        presenter.faceFront();
    }

    private void walkPresenterOut() {
        presenter.walk((PointF) presenter.control.propertyValue("end_loc"));
        presenter.control.hide();
    }


    //////////////////////  STAR BAR  ////////////////////////////////

    @Override
    public void resetStarBar(int count) {
        hideStarBar();
        stars.clear();
        createStarBar(count);
    }

    @Override
    public void showStarBar() {
        for (OBGroup star : stars) {
            attachControl(star);
            star.show();
        }
    }

    @Override
    public void hideStarBar() {
        for (OBGroup star : stars) {
            star.hide();
            detachControl(star);
        }
    }

    @Override
    public void setStartBarColors(List<String> colors) {
        for (int i = 0; i < colors.size(); i++) {
            colorStar(stars.get(i), OBUtils.colorFromRGBString(colors.get(i)));
        }
    }

    private void createStarBar(int count) {
        for (int i = 0; i < count; i++) {
            addStar();
        }
        lockScreen();
        for (int index = 0; index < stars.size(); index++) {
            OBGroup star = stars.get(index);

            DisplayMetrics displayMetrics = new DisplayMetrics();
            MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int width = displayMetrics.widthPixels;
            int height = Math.round(objectDict.get("icon_big").copy().frame.top);

            RectF rect = new RectF(star.width(), star.height(), width - star.width(), height - star.height());

            int starsInARow = Math.round(rect.width() / (star.width() + star.width() / 4));
            int i = index % starsInARow;
            int j = index / starsInARow;
            float w = rect.width() / (starsInARow - 1);
            int numOfRows = stars.size() / starsInARow;
            numOfRows = numOfRows <= 0 ? 1 : numOfRows;
            float h = rect.height() / (
                    stars.size() % starsInARow == 0 && numOfRows != 1 ?
                            numOfRows - 1 : numOfRows
            );
            float x = rect.left + (i * w);
            float y = rect.top + (j * h);

            star.setPosition(x, y);
        }
        unlockScreen();
    }

    private void animateStarBar() {
        try {
            int starCount = stars.size();
            float singleAnimTime = 0.5f;
            float animDelay = 0.1f;
            float animTime = singleAnimTime + starCount * animDelay;
            final float animDelayFrac = animDelay / animTime;
            final float singleAnimFrac = singleAnimTime / animTime;
            for (OBControl con : stars)
                con.setProperty("start_scale", con.scale());
            OBAnim blockAnim = new OBAnimBlock() {
                @Override
                public void runAnimBlock(float frac) {
                    for (int i = 0; i < starCount; i++) {
                        float partFrac = OB_Maths.clamp01((frac - animDelayFrac * i) / singleAnimFrac);
                        OBControl con = stars.get(i);
                        float startScale = (float) con.propertyValue("start_scale");
                        con.setScale(startScale + 0.5f * startScale * OB_Maths.bezef((float) OB_Maths.clamp01((1.0 - Math.abs((partFrac * 2) - 1)))));
                    }
                }
            };

            playSfxAudio("starflash", false);
            OBAnimationGroup.runAnims(Arrays.asList(blockAnim), animTime
                    , true, OBAnim.ANIM_LINEAR, this);
            waitSFX();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void animateStarBarToSmallIcons() {
        try {
            final List<OBAnim> moveAnims = new ArrayList<>();
            final List<OBAnim> rotateAnims = new ArrayList<>();
            for (int i = 0; i < smallIcons.size(); i++) {
                OBControl star = stars.get(i);
                OBGroup targetButton = smallIcons.get(i);
                OBControl targetStar = targetButton.objectDict.get("star");

                OBAnim moveAnim = OBAnim.moveAnim(targetStar.getWorldPosition(), star);
                moveAnim.retrieveInitialValue();
                moveAnims.add(moveAnim);

                OBAnim rotateAnim = OBAnim.rotationAnim((float) Math.toRadians(720) +
                        targetStar.rotation, star);
                rotateAnim.retrieveInitialValue();
                rotateAnims.add(rotateAnim);
            }

            for (int i = 0; i < gridRowCount; i++) {
                final int currentInt = i;
                OBAnim anim = new OBAnimBlock() {
                    @Override
                    public void runAnimBlock(float frac) {
                        try {
                            for (int j = 0; j < gridColumnCount; j++) {
                                int currentNum = (currentInt * gridColumnCount) + j;
                                OBControl star = stars.get(currentNum);
                                if (star != null) {
                                    float partFrac = OB_Maths.bezef((float) OB_Maths.clamp01(
                                            (frac - ((0.5 / gridColumnCount) * j)) / 0.5));

                                    star.setPosition((PointF) moveAnims.get(currentNum)
                                            .valueForT(partFrac));
                                    star.setRotation((float) rotateAnims.get(currentNum)
                                            .valueForT(partFrac));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                };

                playSFX("cf_belltree");
                OBAnimationGroup.runAnims(Collections.singletonList(anim), 1, true,
                        OBAnim.ANIM_EASE_IN_EASE_OUT, this);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addStar() {
        OBGroup star = (OBGroup) objectDict.get("top_bar_star_1").copy();
        colorStar(star, null); // new star doesn't have color
        stars.add(star);
    }

    private void colorStar(OBGroup star, Integer color) {
        OBPath path = (OBPath) star.objectDict.get("star");
        if (color != null) {
            path.setFillColor(color);
            path.setStrokeColor(Color.TRANSPARENT);
        } else {
            path.setFillColor(Color.WHITE);
            path.setStrokeColor(OBUtils.colorFromRGBString(
                    KCIS_ConfigManager.getInstance().getStarBorderColor()
            ));
        }
    }

    //////////////////////  PLAYZONE BOX  //////////////////////////////

    @Override
    public void showPlayZoneBox() {
        OBGroup box = (OBGroup) objectDict.get("box");
        attachControl(box);
        box.show();
    }

    @Override
    public void hidePlayZoneBox() {
        OBGroup box = (OBGroup) objectDict.get("box");
        box.hide();
        detachControl(box);
    }

    @Override
    public void enablePlayZoneBox() {
        lockScreen();
        OBGroup box = (OBGroup) objectDict.get("box");
        box.enable();
        box.setOpacity(1);
        unlockScreen();
    }

    @Override
    public void disablePlayZoneBox() {
        lockScreen();
        OBGroup box = (OBGroup) objectDict.get("box");
        box.disable();
        box.setOpacity(0.5f);
        unlockScreen();
    }

    @Override
    public void shakePlayZoneBox() {
        try {
            OBGroup box = (OBGroup) objectDict.get("box");
            final OBControl glow = box.objectDict.get("lid_glow");
            glow.setOpacity(0);
            glow.show();
            List<List<OBAnim>> gemAnimsOn = new ArrayList<>();
            List<List<OBAnim>> gemAnimsOff = new ArrayList<>();
            for (int i = 1; i < 6; i++) {
                OBGroup gem = (OBGroup) box.objectDict.get(String.format("gem_%d", i));
                List<OBAnim> onAnim = new ArrayList<>();
                List<OBAnim> offAnim = new ArrayList<>();
                for (OBControl cont : gem.filterMembers("glow.*")) {
                    onAnim.add(OBAnim.opacityAnim(1, cont));
                    offAnim.add(OBAnim.opacityAnim(0, cont));
                }
                gemAnimsOn.add(onAnim);
                gemAnimsOff.add(offAnim);
            }
            final OBControl lidOverlay = box.objectDict.get("lid_glow_overlay");
            final float startHeight = box.objectDict.get("lid_0").height();
            final float endHeight = lidOverlay.height();
            final float heightDif = lidOverlay.height() - startHeight;
            final float lidTop = lidOverlay.top();
            lidOverlay.setHeight(startHeight);
            lidOverlay.setTop(lidTop);

            lockScreen();
            box.objectDict.get("lid_glow_group").show();
            box.objectDict.get("lid_0").hide();
            unlockScreen();

            OBAnim lidOpenAnim = new OBAnimBlock() {
                @Override
                public void runAnimBlock(float frac) {
                    lidOverlay.setHeight(startHeight + frac * heightDif);
                    lidOverlay.setTop(lidTop);
                    glow.setOpacity(frac);
                }
            };

            OBAnim lidCloseAnim = new OBAnimBlock() {
                @Override
                public void runAnimBlock(float frac) {
                    lidOverlay.setHeight(endHeight - frac * heightDif);
                    lidOverlay.setTop(lidTop);
                    glow.setOpacity(1 - frac);
                }
            };
            box.setAnchorPoint(OB_Maths.relativePointInRectForLocation(box.objectDict.get("mask_frame").getWorldPosition(), box.getWorldFrame()));
            OBAnim boxShakeLeft = OBAnim.rotationAnim((float) Math.toRadians(-5), box);
            OBAnim boxShakeRight = OBAnim.rotationAnim((float) Math.toRadians(5), box);
            OBAnim boxShakeReset = OBAnim.rotationAnim((float) Math.toRadians(0), box);
            List<List<OBAnim>> fullAnims = new ArrayList<>();
            List<Float> animDurations = new ArrayList<>();
            List<Integer> animEasings = new ArrayList<>();
            int animSize = 8;
            for (int i = 0; i < animSize; i++) {
                List<OBAnim> anims = new ArrayList<>();
                if (i == animSize - 1) {
                    anims.add(boxShakeReset);
                } else {
                    anims.add(i % 2 == 0 ? boxShakeLeft : boxShakeRight);

                }
                anims.add(i % 2 == 0 ? lidOpenAnim : lidCloseAnim);
                if (i > 0 && gemAnimsOn.size() > i - 1)
                    anims.addAll(gemAnimsOn.get(i - 1));
                if (i > 1 && gemAnimsOff.size() > i - 2)
                    anims.addAll(gemAnimsOff.get(i - 2));
                fullAnims.add(anims);
                animDurations.add((i == 0 || i == animSize - 1) ? 0.05f : 0.1f);
                animEasings.add(OBAnim.ANIM_EASE_IN_EASE_OUT);

            }
            registerAnimationGroup(OBAnimationGroup.chainAnimations(fullAnims, animDurations, false, animEasings, 1, this), "glowAnim1");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setPlayZoneBoxClickListener(OnPlayZoneBoxClickEvent action) {
        onPlayZoneBoxClickEvent = action;
    }

    //////////////////////  RECT BAR  //////////////////////////////////

    @Override
    public void resetRectBar(int count) {
        hideRectBar();
        createRectBar(count);
    }

    @Override
    public void showRectBar() {
        attachControl(rectBar);
        rectBar.show();
    }

    @Override
    public void hideRectBar() {
        rectBar.hide();
        detachControl(rectBar);
    }

    @Override
    public void setRectBarColors(List<String> colors) {
        for (int i = 0; i < colors.size(); i++) {
            colorRect(i, OBUtils.colorFromRGBString(colors.get(i)));
        }
    }

    private void createRectBar(int count) {
        OBControl workRect = objectDict.get("week_bar_work_rect");
        OBControl rectBarBlock = objectDict.get("week_bar_block");
        float startX = OB_Maths.relativePointInRectForLocation(rectBarBlock.position(), workRect.frame()).x;
        float blockDist = (1 - startX * 2) / (count - 1.0f);
        Map<String, OBControl> blocks = new ArrayMap<>();
        for (int i = 0; i < count; i++) {
            OBControl blockCopy = rectBarBlock.copy();
            blockCopy.show();
            blockCopy.setPosition(OB_Maths.locationForRect(startX + i * blockDist, 0.5f, workRect.frame()));
            blocks.put(String.format("rect_%d", i), blockCopy);
        }
        rectBar = new OBGroup(new ArrayList<>(blocks.values()));
        rectBar.objectDict = blocks;
    }

    private void colorRect(int index, int color) {
        OBControl rect = rectBar.objectDict.get(String.format("rect_%d", index));
        if (rect != null) {
            rect.setProperty("fill", color);
            rect.setFillColor(color);
        }
    }

    //////////////////////  PRESENTER  /////////////////////////////////

    // TODO: rename method
    public void movedToGridMenuForFirstTimeWithoutRemus(boolean shouldShowRectBar,
                                                        boolean isPlayZoneActive) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                animateStarBar();
                animateGridIconsIn();
                waitForSecs(0.3f);
                playSfxAudio("prog_sq_on", false);
                if (shouldShowRectBar) {
                    showRectBar();
                }
                waitSFX();
                walkPresenterIn((PointF) presenter.control.propertyValue("start_loc"));
                waitForSecs(0.3f);
                presenter.moveHandfromIndex(0, 4, 0.4);
                presenter.speak((List<Object>) (Object) getAudioForScene("grid", "DEMO"), this);
                waitForSecs(0.3f);
                OBControl box = objectDict.get("box");
                float startScale = box.scale();
                float startOpacity = box.opacity();
                box.setScale(box.scale() * 2);
                box.setOpacity(0);
                box.show();
                playSfxAudio("pzicon", false);
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.scaleAnim(startScale, box),
                        OBAnim.opacityAnim(startOpacity, box)),
                        0.5, true, OBAnim.ANIM_EASE_OUT, this);
                waitSFX();
                waitForSecs(0.3f);
                presenter.moveHandfromIndex(4, 2, 0.2);
                presenter.speak((List<Object>) (Object) getAudioForScene("grid", "DEMO2"), this);
                waitForSecs(0.3f);
                if (!isPlayZoneActive) {
                    presenter.speak((List<Object>) (Object) getAudioForScene("grid", "DEMO3"), this);
                }
                presenter.moveHandfromIndex(2, 0, 0.3);
                waitForSecs(0.3f);
                setStatus(STATUS_AWAITING_CLICK);
                walkPresenterOut();
                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void returnedFromPlayZoneMenu() {
        try {
            OBUtils.runOnOtherThread(() -> {
                List<String> audio = getAudioForScene("grid", "PROMPT2");
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time)) {
                    playAudio(audio.get(0));
                    waitAudio();
                }

                if (!statusChanged(time)) {
                    playAudio(audio.get(1));
                    waitAudio();
                }

                if (!statusChanged(time)) {
                    playAudio(audio.get(2));
                    shakePlayZoneBox();
                    waitAudio();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //////////////////////  GRID  //////////////////////////////////////

    @Override
    public void resetGrid(List<String> iconPaths) {
        hideGrid();
        smallIcons.clear();
        createGrid(iconPaths);
    }

    @Override
    public void showGrid() {
        lockScreen();
        for (int i = 0; i < smallIcons.size(); i++) {
            OBGroup icon = smallIcons.get(i);
            attachControl(icon);
            icon.show();
        }
        unlockScreen();
    }

    @Override
    public void hideGrid() {
        for (int i = 0; i < smallIcons.size(); i++) {
            OBGroup icon = smallIcons.get(i);
            icon.hide();
            detachControl(icon);
        }
    }

    @Override
    public void shakeSmallIcon(int index, long duration) {
        try {
            final OBControl icon = smallIcons.get(index);
            if (icon != null) {
                OBUtils.runOnOtherThread(() -> {
                    waitForSecs(0.5f);
                    float animAngle = 7;
                    long endTime = System.currentTimeMillis() + duration;
                    while (true) {
                        if (System.currentTimeMillis() >= endTime) break;
                        OBAnimationGroup.runAnims(Collections.singletonList(OBAnim.rotationAnim((float) Math.toRadians(animAngle), icon)),
                                0.05, true, OBAnim.ANIM_EASE_OUT, GridMenu.this);
                        if (System.currentTimeMillis() >= endTime) break;
                        for (int i = 0; i < 3; i++) {
                            OBAnimationGroup.runAnims(Collections.singletonList(OBAnim.rotationAnim((float) Math.toRadians(-animAngle), icon)),
                                    0.1, true, OBAnim.ANIM_EASE_IN_EASE_OUT, GridMenu.this);
                            if (System.currentTimeMillis() >= endTime) break;
                            OBAnimationGroup.runAnims(Collections.singletonList(OBAnim.rotationAnim((float) Math.toRadians(animAngle), icon)),
                                    0.1, true, OBAnim.ANIM_EASE_IN_EASE_OUT, GridMenu.this);
                            if (System.currentTimeMillis() >= endTime) break;
                        }
                        OBAnimationGroup.runAnims(Collections.singletonList(OBAnim.rotationAnim(0, icon)), 0.05, true, OBAnim.ANIM_EASE_OUT, GridMenu.this);
                        if (System.currentTimeMillis() >= endTime) break;
                        waitForSecs(1f);
                    }
                    icon.setRotation(0);
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void animateStarToSmallIcon(int smallIconIndex, String color) {
        try {
            OBUtils.runOnOtherThread(() -> {
                OBGroup button = smallIcons.get(smallIconIndex);
                OBGroup target = (OBGroup) button.objectDict.get("star");
                button.setProperty("completed", true);
                PointF targetLoc = target.getWorldPosition();
                OBGroup star = (OBGroup) target.copy();
                star.setShadowOpacity(0);
                star.setZPosition(50);
                star.setRotation(0);
                star.setScale(star.scale() * 5);
                star.setPosition(targetLoc);
                star.setLeft(bounds().width());
                star.setShadowOpacity(0);
                colorStar(star, OBUtils.colorFromRGBString(color));
                attachControl(star);
                playAudio(getAudioForScene("sfx", "onestar2").get(0));
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.moveAnim(targetLoc, star),
                        OBAnim.rotationAnim((float) Math.toRadians(720) + target.rotation, star),
                        OBAnim.scaleAnim(objectDict.get("icon_small_star").scale(), star))
                        , 1, true, OBAnim.ANIM_EASE_OUT, this);
                playSfxAudio("starsettle", false);
                lockScreen();
                colorStar(target, OBUtils.colorFromRGBString(color));
                unlockScreen();
                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.opacityAnim(0, star), OBAnim.scaleAnim(star.scale() * 1.5f, star))
                        , 0.4, true, OBAnim.ANIM_LINEAR, this);
                detachControl(star);
                waitSFX();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setOnSmallIconClickListener(OnSmallIconClickEvent action) {
        onSmallIconClickEvent = action;
    }

    private void createGrid(List<String> iconPaths) {
        lockScreen();
        OBControl workrect = objectDict.get("work_rect");
        workrect.setScale(1.2f);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width = displayMetrics.widthPixels;
        OBControl templateControl = objectDict.get("icon_small");
        workrect.setWidth(width - (templateControl.width() + templateControl.width() / 1.5f));

        gridColumnCount = Math.round(workrect.width() / objectDict.get("icon_small").width());
        gridRowCount = iconPaths.size() / gridColumnCount;
        gridRowCount = iconPaths.size() % gridColumnCount == 0 ? gridRowCount : ++gridRowCount;

        for (int i = 0; i < iconPaths.size(); i++) {
            addSmallIcon(i, iconPaths.get(i), iconPaths.size());
        }
        unlockScreen();
    }

    private void addSmallIcon(int index, String iconPath, int totalIconCount) {
        OBControl workrect = objectDict.get("work_rect");
        workrect.setScale(1.2f);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int width = displayMetrics.widthPixels;
        OBControl templateControl = objectDict.get("icon_small");
        workrect.setWidth(width - (templateControl.width() + templateControl.width() / 1.5f));
        OBImage icon = getSmallIconImage(iconPath);

        int i = index % gridColumnCount;
        int j = index / gridColumnCount;
        float w = workrect.width() / (gridColumnCount - 1);
        int verticalRectDivision = totalIconCount / gridColumnCount;
        verticalRectDivision = verticalRectDivision <= 1 ? 2 : verticalRectDivision;
        float h = workrect.height() / (
                totalIconCount % gridColumnCount == 0 && verticalRectDivision != 2 ?
                        verticalRectDivision - 1 : verticalRectDivision
        );
        float x = workrect.left() + (i * w);
        float y = workrect.top() + (j * h);

        icon.setPosition(x, y);

        OBGroup smallStar = (OBGroup) objectDict.get("icon_small_star");
        PointF relativeStarLoc = OB_Maths.relativePointInRectForLocation(smallStar.position(),
                objectDict.get("icon_small").frame());

        OBGroup star = (OBGroup) smallStar.copy();

        icon.setZPosition(1);
        star.setZPosition(2);

        star.setPosition(OB_Maths.locationForRect(relativeStarLoc, icon.frame()));
        star.show();
        colorStar(star, null);
        OBGroup groupIcon = new OBGroup(Collections.singletonList(icon));
        OBGroup buttonGroup = new OBGroup(Arrays.asList(groupIcon, star));
        buttonGroup.objectDict.put("star", star);
        buttonGroup.objectDict.put("icon", icon);
        setObjectShadow(groupIcon, icon);
        icon.setShadowOpacity(0);
        groupIcon.sizeBoundsToShadow();
        buttonGroup.hide();
        detachControl(buttonGroup);
        smallIcons.add(buttonGroup);
    }

    private void animateGridIconsIn() {
        try {
            for (int i = 0 ; i < smallIcons.size() ; i++) {
                playSfxAudio("starblank", false);
                smallIcons.get(i).objectDict.get("star").hide();
                smallIcons.get(i).show();
                attachControl(smallIcons.get(i));
                shakeSmallIcon(i, 500);
                waitForSecs(0.3f);
            }
            waitForSecs(1f);
            animateStarBarToSmallIcons();
            waitSFX();
            waitForSecs(0.5f);
            lockScreen();
            hideStarBar();
            for (OBGroup iconGroup : smallIcons)
                iconGroup.objectDict.get("star").show();
            playSfxAudio("starblank", false);
            unlockScreen();
            waitSFX();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private OBImage getSmallIconImage(String iconPath) {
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

        OBControl templateControl = objectDict.get("icon_small");
        icon.setPosition(templateControl.position());
        OBMisc.scaleControlToControl(icon, templateControl, false);
        setObjectShadow(icon, templateControl);

        return icon;
    }

    //////////////////////  GRID BUTTONS  ////////////////////////

    @Override
    public void showNextGridButton() {
        attachControl(nextGridButton);
        nextGridButton.show();
    }

    @Override
    public void hideNextGridButton() {
        nextGridButton.hide();
        detachControl(nextGridButton);
    }

    @Override
    public void enableNextGridButton() {
        nextGridButton.enable();
        nextGridButton.setOpacity(1f);
    }

    @Override
    public void disableNextGridButton() {
        nextGridButton.disable();
        nextGridButton.setOpacity(0.5f);
    }

    @Override
    public void setOnNextGridButtonClickListener(OnNextGridButtonClickEvent action) {
        onNextGridButtonClickEvent = action;
    }

    @Override
    public void showPreviousGridButton() {
        attachControl(previousGridButton);
        previousGridButton.show();
    }

    @Override
    public void hidePreviousGridButton() {
        previousGridButton.hide();
        detachControl(previousGridButton);
    }

    @Override
    public void enablePreviousGridButton() {
        previousGridButton.enable();
        previousGridButton.setOpacity(1f);
    }

    @Override
    public void disablePreviousGridButton() {
        previousGridButton.disable();
        previousGridButton.setOpacity(0.5f);
    }

    @Override
    public void setOnPreviousGridButtonClickListener(OnPreviousGridButtonClickEvent action) {
        onPreviousGridButtonClickEvent = action;
    }

    @Override
    public void setBottomRightLabel(String text) {
        bottomRightLabel.setString(text);
    }
}
