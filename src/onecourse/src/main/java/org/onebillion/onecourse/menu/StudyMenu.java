package org.onebillion.onecourse.menu;

import android.annotation.SuppressLint;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.view.View;

import org.danakapp.danak.core.asset.AssetUtils;
import org.danakapp.danak.core.date.DayHelper;
import org.onebillion.animation.OBAnim;
import org.onebillion.animation.OBAnimationGroup;
import org.onebillion.controller.OBMainViewController;
import org.onebillion.media.OBImageManager;
import org.onebillion.model.OB_MutFloat;
import org.onebillion.onecourse.OC_Menu;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBMisc;
import org.onebillion.utils.OBUtils;
import org.onebillion.utils.OB_Maths;
import org.onebillion.widget.OBControl;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBImage;
import org.onebillion.widget.OBLabel;
import org.onebillion.widget.OBPath;
import org.onebillion.widget.OBPresenter;
import org.onebillion.xml.OBXMLManager;
import org.onebillion.xml.OBXMLNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

public class StudyMenu extends OC_Menu implements IStudyMenu {
    public static String ClassName = "StudyMenu";
    private OBImage currentBigIcon, nextBigIcon;
    private final ReentrantLock presenterLock = new ReentrantLock();
    private OBLabel bottomRightLabel;
    private OnBigIconClickEvent onBigIconClickEvent;
    private PresenterIntroduction presenterIntroduction;
    private OBPresenter listPresenter;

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

        // load localizations
        localisations = loadLocalisations(getLocalPath("_localisations.xml"));

        // bottom right label
        bottomRightLabel = new OBLabel("88888888888888888888", AssetUtils.INSTANCE.getStandardTypeFace(),
                applyGraphicScale(30));
        bottomRightLabel.show();
        bottomRightLabel.setString("---");
        bottomRightLabel.setPosition(OB_Maths.locationForRect(0.97f, 0.9f, this.bounds()));
        bottomRightLabel.setRight(this.bounds().width() - applyGraphicScale(10));
        bottomRightLabel.setColour(Color.BLACK);
        attachControl(bottomRightLabel);

        // presenter
        presenterIntroduction = new PresenterIntroduction("introduction.xml");
        listPresenter = presenterIntroduction.presenters.get(presenterIntroduction.presenters.size() - 1).getObPresenter();
    }

    @Override
    public void start() {
    }

    @Override
    public void open(int buttonFlags, String parameters) {
        super.open(buttonFlags, parameters);

        String appCode = ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            ConfigManager.getInstance()
                    .updateConfigPaths("menu", true, "fa");
            OBMainViewController.getInstance()
                    .pushViewControllerWithInstance(this, false, true,
                            parameters, true);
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
        if (Math.abs(pt.x - listPresenter.control.position().x) < applyGraphicScale(10))
            return;
        if (listPresenter.control.hidden) {
            listPresenter.control.setPosition((PointF) listPresenter.control.propertyValue("end_loc"));
            listPresenter.control.show();
        }
        listPresenter.walk(pt);
        listPresenter.faceFront();
    }

    private void walkPresenterOut() {
        listPresenter.walk((PointF) listPresenter.control.propertyValue("end_loc"));
        listPresenter.control.hide();
    }

    private void walkPresentersIn() {
        for (int i = 0; i < presenterIntroduction.presenters.size(); i++) {
            OBPresenter presenter = presenterIntroduction.presenters.get(i).obPresenter;
            OBUtils.runOnOtherThread(() -> {
                PointF pt = (PointF) presenter.control.propertyValue("start_loc");
                if (Math.abs(pt.x - presenter.control.position().x) < applyGraphicScale(10))
                    return;
                if (presenter.control.hidden) {
                    presenter.control.setPosition((PointF) presenter.control.propertyValue("end_loc"));
                    presenter.control.show();
                }
                presenter.walk(pt);
                presenter.faceFront();
            });
        }
    }

    private void setObjectShadow(OBControl obj, OBControl shadow) {
        obj.setShadow(shadow.getShadowRadius(), shadow.getShadowOpacity(), shadow.getShadowOffsetX(), shadow.getShadowOffsetY(), shadow.getShadowColour());
    }

    private OBLabel loadDayOfTheWeekLabel(int dayNum) {
        OBControl box = objectDict.get("text_box");
        OBGroup star = (OBGroup) objectDict.get("top_bar_star_1").copy();
        box.setFrame(box.left(), star.height(), box.right(), box.bottom() + star.height());
        @SuppressLint("DefaultLocale") String dayName = this.localisations.get(String.format("day_%s", dayNum));
        OBLabel label = new OBLabel(dayName, AssetUtils.INSTANCE.getStandardTypeFace(), box.height() / 82.0f * 80);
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

                DisplayMetrics displayMetrics = Resources.getSystem().getDisplayMetrics();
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
                    ConfigManager.getInstance().getStarBorderColor()
            ));
        }
    }

    //////////////////////  PRESENTER  ////////////////////////////////
    @Override
    public void sayYouKnowWhatToDo() {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                playButtonAudio("you_know_what_to_do");

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayNowTouchThisBigButton(String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                walkPresenterIn((PointF) listPresenter.control.propertyValue("start_loc"));
                animateBigIcon(iconPath, false);
                listPresenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "now_touch_this_big_button",
                                "DEMO"), this);
                waitForSecs(0.3f);
                listPresenter.moveHandfromIndex(3, 0, 0.2f);
                walkPresenterOut();
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time))
                    playButtonAudio("now_touch_this_big_button", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayLetsSeeWhatsNext() {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                walkPresenterIn((PointF) listPresenter.control.propertyValue("start_loc"));
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "lets_see_whats_next",
                                "DEMO"), this);
                waitForSecs(0.3f);
                listPresenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "lets_see_whats_next",
                                "DEMO2"), this);
                waitForSecs(0.3f);
                listPresenter.moveHandfromIndex(3, 0, 0.2f);
                walkPresenterOut();
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time))
                    playButtonAudio("lets_see_whats_next", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayIntroduction(String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                playSfxAudio("musical_sting", false);
                walkPresentersIn();
                waitSFX();
                waitForSecs(0.3f);
                for (int i = 0; i < presenterIntroduction.getPhraseAudios().size(); i++) {
                    PresenterIntroduction.Phrase phrase = presenterIntroduction.getPhraseAudios().get(i);
                    phrase.getPresenter().getObPresenter().speak(List.of(Objects.requireNonNull(phrase.getAudioFile())), this);
                    waitAudio();
                    waitForSecs(0.3f);
                }
                waitForSecs(0.5f);
                for (PresenterIntroduction.Presenter presenter : presenterIntroduction.getPresenters()) {
                    OBUtils.runOnOtherThread(() -> {
                        if (presenter.getPresenterPrefix() == getPresenterPrefix()) {
                            presenter.getObPresenter().walk(
                                    (PointF) presenter.getObPresenter().control.propertyValue("final_loc"));
                            presenter.getObPresenter().faceFront();
                        } else {
                            presenter.getObPresenter().walk(
                                    (PointF) presenter.getObPresenter().control.propertyValue("end_loc"));
                            presenter.getObPresenter().control.hide();
                        }
                    });
                }
                waitForSecs(0.3f);
                lockScreen();
                showStarBar();
                playSfxAudio("allstar", false);
                unlockScreen();
                waitSFX();
                waitForSecs(0.3f);
                animateBigIcon(iconPath, false);
                listPresenter.moveHandfromIndex(0, 3, 0.2);
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "introduction",
                                "DEMO2"), this);
                waitForSecs(0.3f);
                waitSFX();
                listPresenter.moveHandfromIndex(3, 0, 0.2);
                walkPresenterOut();
                long time = setStatus(STATUS_AWAITING_CLICK);
                if (!statusChanged(time))
                    playButtonAudio("introduction", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayGreetingAndDay(String iconPath) {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();
                setStatus(STATUS_BUSY);

                PointF loc = new PointF(0.5f * this.bounds().width(), listPresenter.control.position().y);
                playSfxAudio("musical_sting", false);
                walkPresenterIn(loc);
                waitSFX();
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "greeting", "DEMO"), this);
                waitForSecs(0.3f);
                OBLabel dayLabel;
                int dayNum = DayHelper.getCurrentDayOfWeek();
                dayLabel = loadDayOfTheWeekLabel(dayNum);
                playSfxAudio("dayon", false);
                dayLabel.show();
                waitSFX();
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) Arrays.asList(getAudioForScene(
                                "greeting",
                                "DEMO2").get(dayNum - 1)), this);
                waitForSecs(0.3f);

                List<String> audios = getAudioForScene(
                        "greeting", "DEMO3");
                listPresenter.speak(
                        (List<Object>) (Object) Arrays.asList(
                                audios.get(OB_Maths.randomInt(0,
                                        audios.size() - 1))), this);
                waitForSecs(0.3f);
                listPresenter.walk((PointF) listPresenter.control.propertyValue("start_loc"));
                listPresenter.faceFront();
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
                listPresenter.moveHandfromIndex(0, 3, 0.2f);
                waitForSecs(0.3f);
                listPresenter.speak(
                        (List<Object>) (Object) getAudioForScene(
                                "greeting",
                                "DEMO4"), this);
                waitForSecs(0.3f);
                listPresenter.moveHandfromIndex(3, 0, 0.2f);
                walkPresenterOut();
                long time = setStatus(STATUS_AWAITING_CLICK);
                waitForSecs(5f);
                if (!statusChanged(time))
                    playButtonAudio("greeting", time);

                presenterLock.unlock();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sayTouchTheBigButton() {
        try {
            OBUtils.runOnOtherThread(() -> {
                presenterLock.lock();

                long time = setStatus(STATUS_AWAITING_CLICK);
                OBMisc.doSceneAudio(4,
                        "default", time, this);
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

    class PresenterIntroduction {
        private final List<Presenter> presenters = new ArrayList<>();
        private final List<Phrase> phraseAudios = new ArrayList<>();

        public PresenterIntroduction(String xmlPath) {
            OBXMLNode xmlNode;
            try {
                OBXMLManager xmlManager = new OBXMLManager();
                List<OBXMLNode> xl = xmlManager.parseFile(AssetUtils.INSTANCE.getInputStreamForPath(getConfigPath(xmlPath)));
                xmlNode = xl.get(0);
                OBXMLNode objects = xmlNode.childrenOfType("objects").get(0);

                List<String> enterOrder = Arrays.asList(objects.attributes.get("enter_order").split(","));
                List<String> randomPresenters = new ArrayList<>();
                Map<String, OBGroup> presenterImages = new HashMap<>();
                for (OBXMLNode object : objects.children) {
                    String presenterPrefix = object.attributeStringValue("id");
                    if (Objects.equals(presenterPrefix, "DEFAULT")) {
                        presenterPrefix = "";
                    } else {
                        presenterPrefix += "_";
                    }
                    String posstr = (String) object.attributes.get("pos");
                    PointF pos = null;
                    if (posstr != null) {
                        pos = OBUtils.pointFromString(posstr);
                    }
                    String src = object.attributeStringValue("src");
                    if (!enterOrder.contains(object.attributeStringValue("id"))) {
                        randomPresenters.add(presenterPrefix);
                    }
                    presenterImages.put(presenterPrefix, loadVectorWithName(src, pos, new RectF(bounds()), false));
                }
                if (enterOrder.contains("LIST")) {
                    randomPresenters.remove(getPresenterPrefix());
                }
                Collections.shuffle(randomPresenters);
                Map<String, Presenter> presenterMap = new HashMap<>();
                for (int i = 0; i < enterOrder.size(); i++) {
                    if (Objects.equals(enterOrder.get(i), "LIST")) {
                        Presenter presenter = new Presenter(getPresenterPrefix(), setupPresenter(presenterImages.get(getPresenterPrefix()), i + 1, enterOrder.size()));
                        presenters.add(presenter);
                        presenterMap.put(getPresenterPrefix(), presenter);
                    } else if (Objects.equals(enterOrder.get(i), "RANDOM")) {
                        String presenterPrefix = randomPresenters.get(0);
                        Presenter presenter = new Presenter(presenterPrefix, setupPresenter(presenterImages.get(presenterPrefix), i + 1, enterOrder.size()));
                        presenters.add(presenter);
                        presenterMap.put(presenterPrefix, presenter);
                        randomPresenters.remove(0);
                    } else {
                        String presenterPrefix = "";
                        if (!Objects.equals(enterOrder.get(i), "DEFAULT")) {
                            presenterPrefix = enterOrder.get(i) + "_";
                        }
                        Presenter presenter = new Presenter(presenterPrefix, setupPresenter(presenterImages.get(presenterPrefix), i + 1, enterOrder.size()));
                        presenters.add(presenter);
                        presenterMap.put(presenterPrefix, presenter);
                    }
                }

                OBXMLNode phrases = xmlNode.childrenOfType("phrases").get(0);
                for (OBXMLNode phrase : phrases.children) {
                    int index = Integer.parseInt(phrase.attributeStringValue("index"));
                    String presenter = phrase.attributeStringValue("presenter");
                    String presenterPrefix = "";
                    if (Objects.equals(presenter, "LIST")) {
                        presenterPrefix = getPresenterPrefix();
                    } else if (!Objects.equals(presenter, "DEFAULT")) {
                        presenterPrefix = presenter + "_";
                    }
                    String phraseAudioFile = presenterPrefix + phrase.contents;
                    phraseAudios.add(index, new Phrase(presenterMap.get(presenterPrefix), phraseAudioFile));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private OBPresenter setupPresenter(OBGroup presenterImage, int presenterOrder, int presentersCount) {
            int firstPresenterX = bounds().width() / (presentersCount + 1);
            OBPresenter presenter = OBPresenter.characterWithGroup(presenterImage);
            presenter.control.setZPosition(200);
            presenter.control.setProperty("final_loc", new PointF(presenter.control.position().x, presenter.control.position().y));
            presenter.control.setProperty("start_loc", new PointF(firstPresenterX * presenterOrder, presenter.control.position().y));
            presenter.faceFront();
            presenter.control.setRight(0);
            presenter.control.setProperty("end_loc", new PointF(firstPresenterX * presenterOrder - bounds().width(), presenter.control.position().y));
            attachControl(presenter.control);
            presenter.control.setHidden(true);
            return presenter;
        }

        public List<Presenter> getPresenters() {
            return presenters;
        }

        public List<Phrase> getPhraseAudios() {
            return phraseAudios;
        }

        class Presenter {
            private final String presenterPrefix;
            private final OBPresenter obPresenter;

            public Presenter(String presenterPrefix, OBPresenter obPresenter) {
                this.presenterPrefix = presenterPrefix;
                this.obPresenter = obPresenter;
            }

            public String getPresenterPrefix() {
                return presenterPrefix;
            }

            public OBPresenter getObPresenter() {
                return obPresenter;
            }
        }

        class Phrase {
            private final Presenter presenter;
            private final String audioFile;

            public Phrase(Presenter presenter, String audioFile) {
                this.presenter = presenter;
                this.audioFile = audioFile;
            }

            public Presenter getPresenter() {
                return presenter;
            }

            public String getAudioFile() {
                return audioFile;
            }
        }
    }
}
