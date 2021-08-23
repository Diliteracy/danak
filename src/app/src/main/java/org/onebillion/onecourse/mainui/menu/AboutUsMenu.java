package org.onebillion.onecourse.mainui.menu;

import android.graphics.Color;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.DisplayMetrics;

import org.onebillion.onecourse.core.model.OBFont;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.widget.OBControl;
import org.onebillion.onecourse.widget.OBLabel;

public class AboutUsMenu extends OC_Menu implements IAboutUsMenu {
    public static String ClassName = "AboutUsMenu";
    private OBControl screenOverlay;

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

        // show white background
        screenOverlay = new OBControl();
        screenOverlay.setFrame(new RectF(bounds()));
        screenOverlay.setBackgroundColor(Color.WHITE);
        screenOverlay.setZPosition(60);
        attachControl(screenOverlay);
        screenOverlay.show();

        DisplayMetrics displayMetrics = new DisplayMetrics();
        MainActivity.mainActivity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenWidth = displayMetrics.widthPixels;
        int screenHeight = displayMetrics.heightPixels;

        Typeface font = OBUtils.standardTypeFace();
        float textSize = applyGraphicScale(30);
        OBFont obFont = new OBFont(font,textSize);
        OBLabel text = new OBLabel("نرم\u200Cافزار داناک بومی\u200Cسازی\u200Cشده\u200Cی نرم\u200Cافزاری به نام onecourse  و بخشی از یک پروژه\u200Cی سوادآموزی\n" +
                "به نام سوادآموزی D یا سوادآموزی دیجیتال است که با هدف گسترش سوادآموزی در جغرافیای\n" +
                "زبان فارسی در سرتاسر جهان و به ویژه برای کودکان در مناطق کم\u200Cبرخوردار ایران، افغانستان\n" +
                "و تاجیکستان طراحی و برنامه\u200Cریزی شده است. سازمان KCIS و انجمن یاران دانش و مهر پشتیبان\n" +
                "مالی و معنوی این برنامه \u200Cاند و هدف بزرگ\u200Cتر آن\u200Cها گسترش علم و دانش از راه نرم\u200Cافزارهای دیجیتال\n" +
                "و افزارهای هوشمند و دسترس\u200Cپذیر کردن آن برای همه\u200Cی کودکان در این مناطق است.\n" +
                "\n" +
                "مدیر پروژه\n" +
                "محسن دیبایی\n" +
                "\n" +
                "مدیر تیم فنی\n" +
                "پویان بهنام قادر\n" +
                "\n" +
                "مدیران تیم محتوا\n" +
                "آزاده خلیفی- عادله خلیفی", obFont);
        text.setColour(Color.BLACK);
        text.sizeToBoundingBox();
        text.setPosition(screenWidth / 2f, screenHeight / 2f);
        text.setBackgroundColor(Color.WHITE);
        text.setZPosition(80);
        text.show();
        attachControl(text);
    }

    @Override
    public void open() {
        String appCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        if (appCode != null) {
            MainViewController()
                    .pushViewControllerWithNameConfig(AboutUsMenu.ClassName, appCode,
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
}
