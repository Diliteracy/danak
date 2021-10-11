package org.onebillion.onecourse.mainui.menu;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.View;

import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBGroup;
import org.onebillion.onecourse.widget.OBImage;
import org.onebillion.onecourse.widget.OBLabel;
import org.onebillion.onecourse.widget.OBPath;
import org.onebillion.onecourse.widget.OBPresenter;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.core.date.DayHelper;
import org.onebillion.onecourse.core.animation.OBAnim;
import org.onebillion.onecourse.core.animation.OBAnimationGroup;
import org.onebillion.onecourse.core.media.OBImageManager;
import org.onebillion.onecourse.core.utils.OBMisc;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.core.utils.OB_Maths;
import org.onebillion.onecourse.core.model.OB_MutFloat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class StudyMenu extends OC_Menu implements IStudyMenu {
    public static String ClassName = "StudyMenu";
    private SecretDialog secretDialog;
    private OBImage currentBigIcon, nextBigIcon;
    private OBPresenter presenter;
    private final ReentrantLock presenterLock = new ReentrantLock();
    private OBLabel bottomRightLabel;
    private OnBigIconClickEvent onBigIconClickEvent;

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

        // create a PasswordVerifier
        secretDialog = new SecretDialog(this);

        // load localizations
        localisations = loadLocalisations(getLocalPath("_localisations.xml"));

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
    }

    @Override
    public void start() {
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(StudyMenu.ClassName, appCode,
                            false, true, null, true);
        }
    }

    @Override
    public void close(Runnable success) {
        try {
            waitSFX();
            waitForSecsNoThrow(2f);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        if (currentBigIcon != null && currentBigIcon.frame.contains(pt.x, pt.y)) {
            setStatus(STATUS_BUSY);
            OBUtils.runOnOtherThread(this::checkBigButton);
        }
        secretDialog.checkSecretTouchBox(pt);
    }

    public SecretDialog getSecretDialog() {
        return secretDialog;
    }

    private void checkBigButton() {
        currentBigIcon.highlight();
        onBigIconClickEvent.onBigIconClick();
    }

    private void playButtonAudio(String event) throws Exception {
        playButtonAudio(event, setStatus(STATUS_AWAITING_CLICK));
    }

    private void playButtonAudio(String event, long time) throws Exception {
        OBMisc.doSceneAudio(4, event, time, this);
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

    private void setObjectShadow(OBControl obj, OBControl shadow) {
        obj.setShadow(shadow.getShadowRadius(), shadow.getShadowOpacity(), shadow.getShadowOffsetX(), shadow.getShadowOffsetY(), shadow.getShadowColour());
    }

    private OBLabel loadDayOfTheWeekLabel(int dayNum) {
        OBControl box = objectDict.get("text_box");
        OBGroup star = (OBGroup) objectDict.get("top_bar_star_1").copy();
        box.setFrame(box.left(), star.height(), box.right(), box.bottom() + star.height());
        @SuppressLint("DefaultLocale") String dayName = this.localisations.get(String.format("day_%s", dayNum));
        OBLabel label = new OBLabel(dayName, OBUtils.standardTypeFace(), box.height() / 82.0f * 80);
        label.setColour(Color.BLACK);
        label.setPosition(box.position());
        label.hide();
        attachControl(label);
        return label;
    }

    //////////////////////  STAR BAR  ////////////////////////////////
    private final ArrayList<OBGroup> stars = new ArrayList<>();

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
    public void setStarBarColors(List<Integer> colors) {
        for (int i = 0; i < colors.size(); i++) {
            colorStar(stars.get(i), colors.get(i));
        }
    }

    @Override
    public void animateStarToPosition(int index, int color) {
        try {
            OBUtils.runOnOtherThread(() -> {
                OBGroup target = stars.get(index);
                OBGroup star = (OBGroup) target.copy();
                star.setShadowOpacity(0);
                star.setZPosition(50);
                star.setScale(star.scale() * 5);

                colorStar(star, color);

                star.setPosition(OB_Maths.locationForRect(1.1f, 0.5f, bounds()));
                attachControl(star);
                OBControl iconRect = objectDict.get("icon_big");
                float extend = iconRect.width() * 0.1f;
                Path path = new Path();
                path.moveTo(star.position().x, star.position().y);
                OBMisc.pathAddCurveToPoint(path, new PointF(iconRect.position().x, iconRect.bottom() + extend),
                        new PointF(star.position().x - extend, star.position().y),
                        new PointF(iconRect.position().x + extend * 5, iconRect.bottom() + extend));

                OBMisc.pathAddCurveToPoint(path, new PointF(iconRect.left() - extend, iconRect.position().y),
                        new PointF(iconRect.position().x - extend * 5, iconRect.bottom() + extend),
                        new PointF(iconRect.left() - extend, iconRect.position().y + extend * 5));

                OBMisc.pathAddCurveToPoint(path, new PointF(iconRect.right() + extend, iconRect.position().y),
                        new PointF(iconRect.left() - extend, iconRect.position().y - extend * 7),
                        new PointF(iconRect.right() + extend, iconRect.position().y - extend * 7));

                OBMisc.pathAddCurveToPoint(path, new PointF(iconRect.left() - extend, iconRect.position().y),
                        new PointF(iconRect.right() + extend, iconRect.position().y + extend * 6),
                        new PointF(iconRect.left() - extend, iconRect.position().y + extend * 6));

//        float alignLeft = extend * (starNum < 5 ? (6 - starNum) * 0.75f : 1);
                float alignLeft = extend;
                OBMisc.pathAddCurveToPoint(path, target.position(),
                        new PointF(iconRect.left() - alignLeft, iconRect.position().y - extend * 6),
                        new PointF(target.position().x, target.position().y + extend * 4));
                playAudio(getAudioForScene("sfx", "onestar").get(0));

                OBAnimationGroup.runAnims(Arrays.asList(OBAnim.pathMoveAnim(star, path, false, 0),
                        OBAnim.rotationAnim((float) Math.toRadians(1440), star),
                        OBAnim.scaleAnim(target.scale(), star))
                        , 1.5, true, OBAnim.ANIM_EASE_OUT, this);
                playSfxAudio("starsettle", false);
                lockScreen();

                colorStar(target, color);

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

    private void createStarBar(int count) {
        for (int i = 0; i < count; i++) {
            addStar();
        }
        lockScreen();
        if (count <= 15) {
            createFifteenOrLessStars();
        } else {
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
        }
        unlockScreen();
    }

    private void createFifteenOrLessStars() {
        for (int index = 0; index < stars.size(); index++) {
            OBGroup star = stars.get(index);
            OBGroup firstTempStar = (OBGroup) objectDict.get("top_bar_star_1").copy();
            OBGroup lastTempStar = (OBGroup) objectDict.get("top_bar_star_15").copy();

            int width = Math.round((lastTempStar.frame.left - star.width() / 2)
                    - (firstTempStar.frame.left - star.width() / 2));
            int height = Math.round(objectDict.get("icon_big").copy().frame.top);
            int marginFromLeft = Math.round(firstTempStar.frame.right - star.width() / 2);

            RectF rect = new RectF(
                    marginFromLeft,
                    star.height(),
                    width + marginFromLeft,
                    height - star.height());

            int i = index % 15;
            float w = rect.width() / 14;
            float h = rect.height() - (star.height() / 2);
            float x = rect.left + (i * w);
            float y = rect.top;

            star.setPosition(x, y);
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

    //////////////////////  PRESENTER  ////////////////////////////////
    @Override
    public void sayYouKnowWhatToDo(String presenterName) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                playButtonAudio(presenterPrefix + "you_know_what_to_do");

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayNowTouchThisBigButton(String presenterName, String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                walkPresenterIn((PointF) presenter.control.propertyValue("start_loc"));
                animateBigIcon(iconPath, false);
                presenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time))
                    presenter.speak(
                            (List<Object>) (Object) getAudioForScene(
                                    presenterPrefix + "now_touch_this_big_button",
                                    "DEMO"), this);
                waitForSecs(0.3f);
                presenter.moveHandfromIndex(3, 0, 0.2f);
                walkPresenterOut();
                if (!statusChanged(time))
                    playButtonAudio(presenterPrefix + "now_touch_this_big_button", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayLetsSeeWhatsNext(String presenterName) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                presenterPrefix + "lets_see_whats_next",
                                "DEMO"), this);
                presenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time))
                    presenter.speak(
                            (List<Object>) (Object) getAudioForScene(
                                    presenterPrefix + "lets_see_whats_next",
                                    "DEMO2"), this);
                waitForSecs(0.3f);
                presenter.moveHandfromIndex(3, 0, 0.2f);
                walkPresenterOut();
                if (!statusChanged(time))
                    playButtonAudio(presenterPrefix + "lets_see_whats_next", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayIntroduction(String presenterName, String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                PointF loc = new PointF(0.5f * this.bounds().width(), presenter.control.position().y);
                playSfxAudio("musical_sting", false);
                walkPresenterIn(loc);
                waitSFX();
                waitForSecs(0.3f);
                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                presenterPrefix + "introduction",
                                "DEMO"), this);
                waitForSecs(0.5f);
                presenter.walk((PointF) presenter.control.propertyValue("start_loc"));
                presenter.faceFront();
                waitForSecs(0.3f);
                lockScreen();
                showStarBar();
                playSfxAudio("allstar", false);
                unlockScreen();
                waitSFX();
                waitForSecs(0.3f);
                animateBigIcon(iconPath, false);
                presenter.moveHandfromIndex(0, 3, 0.2);
                waitForSecs(0.3f);
                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                presenterPrefix + "introduction",
                                "DEMO2"), this);
                waitForSecs(0.3f);
                waitSFX();
                long time = setStatus(STATUS_AWAITING_CLICK);
                presenter.moveHandfromIndex(3, 0, 0.2);
                walkPresenterOut();
                if (!statusChanged(time))
                    playButtonAudio(presenterPrefix + "introduction", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayGreetingAndDay(String presenterName, String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                PointF loc = new PointF(0.5f * this.bounds().width(), presenter.control.position().y);
                playSfxAudio("musical_sting", false);
                walkPresenterIn(loc);
                waitSFX();
                waitForSecs(0.3f);
                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                presenterPrefix + "greeting", "DEMO"), this);
                waitForSecs(0.3f);
                OBLabel dayLabel;
                int dayNum = DayHelper.getCurrentDayOfWeek();
                dayLabel = loadDayOfTheWeekLabel(dayNum);
                playSfxAudio("dayon", false);
                dayLabel.show();
                waitSFX();
                waitForSecs(0.3f);
                presenter.speak(
                        (List<Object>) (Object) Arrays.asList(getAudioForScene(
                                presenterPrefix + "greeting",
                                "DEMO2").get(dayNum - 1)), this);
                waitForSecs(0.3f);

                List<String> audios = getAudioForScene(
                        presenterPrefix + "greeting", "DEMO3");
                presenter.speak(
                        (List<Object>) (Object) Arrays.asList(
                                audios.get(OB_Maths.randomInt(0,
                                        audios.size() - 1))), this);
                waitForSecs(0.3f);
                presenter.walk((PointF) presenter.control.propertyValue("start_loc"));
                presenter.faceFront();
                waitForSecs(0.3f);
                playSfxAudio("dayoff", false);
                if (dayLabel != null)
                    detachControl(dayLabel);
                waitSFX();
                waitForSecs(0.3f);
                lockScreen();
                showStarBar();
                playSfxAudio("allstar", false);
                unlockScreen();
                waitSFX();
                waitForSecs(0.3f);
                animateBigIcon(iconPath, false);
                presenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                long time = setStatus(STATUS_AWAITING_CLICK);
                presenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                presenterPrefix + "greeting",
                                "DEMO4"), this);
                waitForSecs(0.3f);
                if (statusChanged(time)) {
                    presenter.moveHandfromIndex(3, 0, 0.2f);
                    walkPresenterOut();
                }
                waitForSecs(5f);
                if (!statusChanged(time))
                    playButtonAudio(presenterPrefix + "greeting", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayTouchTheBigButton(String presenterName) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();

                String presenterPrefix = presenterName == null
                        || presenterName.isEmpty() ? "" : presenterName.toLowerCase() + "_";

                long time = setStatus(STATUS_AWAITING_CLICK);
                OBMisc.doSceneAudio(4,
                        presenterPrefix + "default", time, this);
                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //////////////////////  BIG ICON  ////////////////////////////////
    private void createBigIcon(String iconPath) {
        lockScreen();
        setBigIconImage(iconPath);
        nextBigIcon.setZPosition(20);
        OBControl templateControl = objectDict.get("icon_big");
        nextBigIcon.setPosition(templateControl.position());
        OBMisc.scaleControlToControl(nextBigIcon, templateControl, false);
        setObjectShadow(nextBigIcon, templateControl);
        nextBigIcon.setLeft(nextBigIcon.left() + this.bounds().width());
        unlockScreen();
    }

    private void setBigIconImage(String iconPath) {
        if (iconPath != null) {
            OB_MutFloat fileScale = new OB_MutFloat(1.0f);
            Bitmap bitmap = OBImageManager.sharedImageManager().bitmapForPath(iconPath, fileScale);
            if (bitmap != null)
                nextBigIcon = new OBImage(bitmap);
        }

        if (nextBigIcon == null) {
            nextBigIcon = loadImageWithName("icon_default", new PointF(0, 0), this.boundsf());
        }
    }

    @Override
    public void showBigIcon() {
        currentBigIcon.show();
        attachControl(currentBigIcon);
        setStatus(STATUS_AWAITING_CLICK);
    }

    @Override
    public void hideBigIcon() {
        detachControl(currentBigIcon);
        currentBigIcon.hide();
    }

    @Override
    public void animateBigIcon(String iconPath, boolean shouldBeReadyForClick) {
        try {
            OBUtils.runOnOtherThread(() -> {
                setStatus(STATUS_BUSY);

                createBigIcon(iconPath);
                nextBigIcon.show();
                attachControl(nextBigIcon);

                playSfxAudio("bigbutton", false);
                List<OBAnim> anims = new ArrayList<>();
                anims.add(OBAnim.propertyAnim("left", nextBigIcon.left() - this.bounds().width(), nextBigIcon));

                if (currentBigIcon != null)
                    anims.add(OBAnim.propertyAnim("left", currentBigIcon.left() - this.bounds().width(), currentBigIcon));
                OBAnimationGroup.runAnims(anims, 0.6, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
                if (currentBigIcon != null)
                    detachControl(currentBigIcon);

                currentBigIcon = nextBigIcon;
                nextBigIcon = null;

                if (shouldBeReadyForClick)
                    setStatus(STATUS_AWAITING_CLICK);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void animateBigIconOut() {
        try {
            OBUtils.runOnOtherThread(() -> {
                setStatus(STATUS_BUSY);

                playSfxAudio("bigbutton", false);
                List<OBAnim> anims = new ArrayList<>();

                if (currentBigIcon != null)
                    anims.add(OBAnim.propertyAnim("left", currentBigIcon.left() - this.bounds().width(), currentBigIcon));
                OBAnimationGroup.runAnims(anims, 0.6, true, OBAnim.ANIM_EASE_IN_EASE_OUT, this);
                if (currentBigIcon != null)
                    detachControl(currentBigIcon);
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setOnBigIconClickListener(OnBigIconClickEvent action) {
        onBigIconClickEvent = action;
    }

    @Override
    public void setBottomRightLabel(String text) {
        bottomRightLabel.setString(text == null ? "---" : text);
    }
}
