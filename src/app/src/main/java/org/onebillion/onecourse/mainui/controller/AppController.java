package org.onebillion.onecourse.mainui.controller;

import android.graphics.Color;
import android.widget.Toast;

import org.onebillion.onecourse.BuildConfig;
import org.onebillion.onecourse.core.cache.PreferencesManager;
import org.onebillion.onecourse.core.database.ApplicationDatabase;
import org.onebillion.onecourse.core.database.entity.ListEntity;
import org.onebillion.onecourse.core.database.entity.ListStatusEntity;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UserActivityEntity;
import org.onebillion.onecourse.core.database.entity.UserEntity;
import org.onebillion.onecourse.core.date.DayHelper;
import org.onebillion.onecourse.core.manager.unit.UnitManager;
import org.onebillion.onecourse.core.thread.OBRunnableSyncUI;
import org.onebillion.onecourse.core.utils.OBSystemsManager;
import org.onebillion.onecourse.core.utils.OBUtils;
import org.onebillion.onecourse.mainui.activity.MainActivity;
import org.onebillion.onecourse.mainui.menu.DisallowHourMenu;
import org.onebillion.onecourse.mainui.menu.GridMenu;
import org.onebillion.onecourse.mainui.menu.IDisallowHourMenu;
import org.onebillion.onecourse.mainui.menu.IGridMenu;
import org.onebillion.onecourse.mainui.menu.ILibraryMenu;
import org.onebillion.onecourse.mainui.menu.IListMenu;
import org.onebillion.onecourse.mainui.menu.ILowBatteryMenu;
import org.onebillion.onecourse.mainui.menu.IPlayZoneMenu;
import org.onebillion.onecourse.mainui.menu.ISplashScreenMenu;
import org.onebillion.onecourse.mainui.menu.IStudyMenu;
import org.onebillion.onecourse.mainui.menu.LibraryMenu;
import org.onebillion.onecourse.mainui.menu.ListMenu;
import org.onebillion.onecourse.mainui.menu.LowBatteryMenu;
import org.onebillion.onecourse.mainui.menu.PlayZoneMenu;
import org.onebillion.onecourse.mainui.menu.SplashScreenMenu;
import org.onebillion.onecourse.mainui.menu.StudyMenu;
import org.onebillion.onecourse.mainui.model.KCIS_ConfigManager;
import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

import static org.onebillion.onecourse.mainui.controller.OBViewController.MainViewController;

public class AppController {

    private static final AppController instance = new AppController();

    public static AppController getInstance() {
        return instance;
    }

    private final AtomicBoolean initialized;
    private final float lowBatteryLevel;
    private final int sessionUnitCount = 15;
    private final List<Integer> starColors = new ArrayList<>();
    private final List<Integer> rectColors = new ArrayList<>();
    private final UnitManager unitManager;
    private final PreferencesManager preferencesManager;

    private List<UnitEntity> currentUnits = new ArrayList<>();
    private UnitEntity currentUnit;
    private List<UnitEntity> playZoneUnits;
    private List<HashMap<String, String>> playZoneMedias;
    private List<UnitEntity> libraryUnitsLevelOne;
    private List<UnitEntity> libraryUnitsLevelTwo;
    private List<UnitEntity> libraryUnitsLevelThree;

    private ISplashScreenMenu splashScreenMenu;
    private IStudyMenu studyMenu;
    private IGridMenu gridMenu;
    private IDisallowHourMenu disallowHourMenu;
    private ILowBatteryMenu lowBatteryMenu;
    private IPlayZoneMenu playZoneMenu;
    private ILibraryMenu libraryMenu;
    private IListMenu listMenu;
    private OBSectionController currentSection;

    ApplicationDatabase database;

    private AppController() {
        lowBatteryLevel = 10;
        initialized = new AtomicBoolean(false);
        unitManager = new UnitManager(
                ApplicationDatabase.getInstance(MainActivity.mainActivity), null);
        preferencesManager = new PreferencesManager(MainActivity.mainActivity);
        this.database = ApplicationDatabase.getInstance(MainActivity.mainActivity);
    }

    private <T> T doOnIOThread(Callable<T> callable) {
        return Single.fromCallable(callable).subscribeOn(Schedulers.io()).blockingGet();
    }

    /**
     * اولین متد بعد از ساخته شدن AppController
     * این متد اولین منو رو اجرا میکند
     */
    public void initialize() {

        // now we are initialized
        initialized.set(true);

        // choose star colors
        Collections.shuffle(KCIS_ConfigManager.getInstance().getStarColors());
        for (String s : KCIS_ConfigManager.getInstance().getStarColors()
                .subList(0, sessionUnitCount)) {
            starColors.add(OBUtils.colorFromRGBString(s));
        }

        // convert rect colors
        for (String s : KCIS_ConfigManager.getInstance().getRectColors()) {
            rectColors.add(OBUtils.colorFromRGBString(s));
        }

        // setup disallow hour menu for child variant
        if (BuildConfig.FLAVOR.toLowerCase().contains("child")) {
            Observable
                    .interval(0, 1, TimeUnit.MINUTES)
                    .subscribeOn(Schedulers.newThread())
                    .observeOn(AndroidSchedulers.mainThread())
                    .doOnNext((ignored) -> {
                        if (DayHelper.isCurrentTimeBetweenDisallowHours(22, 6)
                                && !(currentSection instanceof IDisallowHourMenu)) {
                            MainViewController().cleanUpAll();
                            new DisallowHourMenu().open();
                        } else if (!DayHelper.isCurrentTimeBetweenDisallowHours(22, 6)
                                && currentSection instanceof IDisallowHourMenu) {
                            MainViewController().cleanUpAll();
                            new SplashScreenMenu().open();
                        }
                    })
                    .subscribe();
        }

        // choose units
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        if (currentUserId == -1) {
            // TODO: user menu?
            currentUserId = doOnIOThread(() -> database.userDAO().createUser(new UserEntity("danak", "user")));
            preferencesManager.getUnitExtraDataManager().setCurrentUser(currentUserId);
        }

        long listId = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        if (listId == -1) {
            new ListMenu().open();
            return;
        }

        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                .getCurrentStudyUnitIndex(currentUserId, listId);
        long finalCurrentUserId = currentUserId;
        int lastCompletedUnitStep = doOnIOThread(() ->
                database.userActivityDAO()
                        .getLastUserActivityStepInList(finalCurrentUserId,listId)).intValue();
        if (DayHelper.getCurrentDay() <= preferencesManager
                .getUnitExtraDataManager().getLastWorkDay(currentUserId, listId)) {
            int startStep = Math.max(lastCompletedUnitStep - (currentStudyUnitIndex - 1), 1);
            currentUnits = doOnIOThread(() -> database.unitListDAO().getStudyUnits(listId,
                    startStep, sessionUnitCount));

            if (preferencesManager.getUnitExtraDataManager()
                    .isWorkDayCompleted(currentUserId, listId)) {
                gridOpenedByRemus = true;
                new GridMenu().open();
            } else {
                new SplashScreenMenu().open();
            }
        } else {
            currentUnits = doOnIOThread(() -> database.unitListDAO().getStudyUnits(listId,
                    lastCompletedUnitStep + 1, sessionUnitCount));
            preferencesManager.getUnitExtraDataManager()
                    .setCurrentStudyUnitIndex(currentUserId, listId, 1);
            preferencesManager.getUnitExtraDataManager()
                    .setWorkDayCompleted(currentUserId, listId, false);

            new SplashScreenMenu().open();
        }
    }

    /**
     * با اجرای هر منو و یا یونیت بلافاصله این متد کال میشود.
     * در این متد میتوانیم مطمعن باشیم که منو و یا یونیت ما در حال اجرا است.
     * @param section منو یا یونیتی که اجرا شده است
     */
    public void onSectionStarted(OBSectionController section) {
        currentSection = section;

        if (section instanceof IStudyMenu) {
            studyMenu = (IStudyMenu) section;
            studyMenu.setOnBigIconClickListener(this::studyMenuOnBigIconClick);
            studyMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
            onStudyMenuOpened();
        } else if (section instanceof ISplashScreenMenu) {
            splashScreenMenu = (ISplashScreenMenu) section;
            splashScreenMenu.setOnClickListener(this::onSplashScreenClick);
            splashScreenMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
            onSplashScreenMenuOpened();
        } else if (section instanceof IGridMenu) {
            gridMenu = (IGridMenu) section;
            gridMenu.setOnSmallIconClickListener(this::gridMenuOnSmallIconClick);
            gridMenu.setPlayZoneBoxClickListener(this::gridMenuOnPlayZoneBoxClick);
            gridMenu.setOnNextGridButtonClickListener(this::gridMenuOnNextButtonClicked);
            gridMenu.setOnPreviousGridButtonClickListener(this::gridMenuOnPrevButtonClicked);
            gridMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
            onGridMenuOpened();
        } else if (section instanceof IPlayZoneMenu) {
            playZoneMenu = (IPlayZoneMenu) section;
            playZoneMenu.setOnCircleButtonClickEventListener(this::playZoneMenuOnCircleButtonClick);
            playZoneMenu.setOnMediaThumbnailClickEventListener(this::playZoneMenuOnMediaThumbnailClick);
            playZoneMenu.setOnMediaDeleteButtonClickEventListener(this::playZoneMenuOnMediaDeleteButtonClick);
            onPlayZoneMenuOpened();
        } else if (section instanceof ILibraryMenu) {
            libraryMenu = (ILibraryMenu) section;
            libraryMenu.setOnBookIconClickEventListener(this::libraryOnBookIconClick);
            onLibraryMenuOpened();
        } else if (section instanceof IListMenu) {
            listMenu = (IListMenu) section;
            listMenu.setOnButtonClickListener(this::listOnButtonClick);
            onListMenuOpened();
        } else if (section instanceof IDisallowHourMenu) {
            disallowHourMenu = (IDisallowHourMenu) section;
            onDisallowHourMenuOpened();
        } else if (section instanceof ILowBatteryMenu) {
            lowBatteryMenu = (ILowBatteryMenu) section;
            onLowBatteryMenuOpened();
        }
    }

    /**
     * به محض خارج شدن از یک منو یا یونیت این متد کال میشود
     * @param section منو یا یونیتی که از آن خارج شده ایم
     */
    public void onSectionExited(OBSectionController section) {
        if (studyMenu != null && studyMenu.equals(section)) {
            onStudyMenuClosed(true);
        } else if (splashScreenMenu != null && splashScreenMenu.equals(section)) {
            onSplashScreenMenuClosed(true);
        } else if (gridMenu != null && gridMenu.equals(section)) {
            onGridMenuClosed(true);
        } else if (playZoneMenu != null && playZoneMenu.equals(section)) {
            onPlayZoneMenuClosed(true);
        } else if (libraryMenu != null && libraryMenu.equals(section)) {
            onLibraryMenuClosed(true);
        } else if (listMenu != null && listMenu.equals(section)) {
            onListMenuClosed(true);
        } else if (disallowHourMenu != null && disallowHourMenu.equals(section)) {
            onDisallowHourMenuClosed(true);
        } else if (lowBatteryMenu != null && lowBatteryMenu.equals(section)) {
            onLowBatteryMenuClosed(true);
        }
    }

    /**
     * با تغییر وضعیت باتری این متد کال میشود
     * @return true به معنی این است که باتری از حد مجاز کمتر است
     */
    public boolean onBatteryStatusReceived() {
        // don't do anything if we are not initialized
        if (!initialized.get()) return false;

        float level = OBSystemsManager.sharedManager.getBatteryLevel();
        // battery is good enough
        if (level >= lowBatteryLevel) {
            if (lowBatteryMenu != null) {
                lowBatteryMenu.close(() -> onLowBatteryMenuClosed(false));
            }
            return false;
        }

        // low battery
        if (lowBatteryMenu == null) {
            // تمام لایه های زیرین باید حذف بشن
            MainViewController().cleanUpAll();

            // نمایش منو
            new LowBatteryMenu().open();
            return true;
        }
        lowBatteryMenu.refresh();
        return true;
    }

    /**
     * وقتی بر روی دکمه back زده میشود این متد کال میشود
     * @param previousSection منو یا یونیتی که با استفاده از دکمه بازگشت از آن خارج شدیم
     * @param currentSection منو یا یونیتی فعلی
     */
    public void onBackButtonClicked(OBSectionController previousSection,
                                    OBSectionController currentSection) {
        if (currentSection instanceof IStudyMenu && !(previousSection instanceof IListMenu)) {
            long currentUser = preferencesManager.getUnitExtraDataManager().getCurrentUser();
            long activeList = preferencesManager
                    .getUnitExtraDataManager().getActiveStudyList(currentUser);
            int currentStudyUnitIndex = preferencesManager
                    .getUnitExtraDataManager().getCurrentStudyUnitIndex(currentUser, activeList);

            long lastStep = Math.max(doOnIOThread(() -> database.userActivityDAO()
                    .getLastUserActivityStepInList(currentUser, activeList)), 1);
            long unitListId = doOnIOThread(() -> database.unitListDAO()
                    .getUnitList(activeList, lastStep + 1).getId());

            doOnIOThread(() -> database.userActivityDAO().setUserActivity(new UserActivityEntity(currentUser, unitListId,
                    System.currentTimeMillis(), true)));
            
            starColors.remove(currentStudyUnitIndex);
            starColors.add(currentStudyUnitIndex, Color.WHITE);

            if (currentUnits.size() > currentStudyUnitIndex) {
                preferencesManager.getUnitExtraDataManager()
                        .setCurrentStudyUnitIndex(currentUser, activeList, currentStudyUnitIndex + 1);
                goToNextStudyUnit();
            } else {
                new GridMenu().open();
            }
        } else if (previousSection instanceof IPlayZoneMenu && currentSection instanceof IGridMenu) {
            onBackToGridMenuFromPlayZoneMenu();
        }
    }

    ////////////////////// SPLASH SCREEN MENU //////////////////////

    /**
     * زمانی که SplashScreenMenu باز میشود این متد کال میشود
     */
    private void onSplashScreenMenuOpened() {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        preferencesManager.getUnitExtraDataManager()
                .setLastWorkDay(currentUserId, activeList, DayHelper.getCurrentDay());
    }

    private void onSplashScreenClick() {
        splashScreenMenu.close(() -> onSplashScreenMenuClosed(false));
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        if (preferencesManager.getUnitExtraDataManager().isWorkDayCompleted(currentUserId, activeList)) {
            gridOpenedByRemus = true;
            new GridMenu().open();
        } else {
            new StudyMenu().open();
        }
    }

    /**
     * زمانی که SplashScreenMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onSplashScreenMenuClosed(boolean sectionExited) {
        splashScreenMenu = null;
    }

    ////////////////////// LOW BATTERY MENU //////////////////////

    /**
     * زمانی که LowBatteryMenu باز میشود این متد کال میشود
     */
    private void onLowBatteryMenuOpened() {

    }

    /**
     * زمانی که LowBatteryMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onLowBatteryMenuClosed(boolean sectionExited) {
        lowBatteryMenu = null;
    }

    ////////////////////// DISALLOW HOUR MENU //////////////////////

    /**
     * زمانی که DisallowHourMenu باز میشود این متد کال میشود
     */
    private void onDisallowHourMenuOpened() {

    }

    /**
     * زمانی که DisallowHourMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onDisallowHourMenuClosed(boolean sectionExited) {
        disallowHourMenu = null;
    }


    ////////////////////// STUDY MENU ///////////////////////////

    /**
     * زمانی که StudyMenu باز میشود این متد کال میشود
     */
    private void onStudyMenuOpened() {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                .getCurrentStudyUnitIndex(currentUserId, activeList);

        studyMenu.resetStarBar(currentUnits.size());
        if (currentStudyUnitIndex != 1)
            studyMenu.setStarBarColors(starColors.subList(0, currentStudyUnitIndex - 1));

        if (currentStudyUnitIndex < currentUnits.size()) {
            goToNextStudyUnit();
        } else {
            new GridMenu().open();
        }
    }

    /**
     * وقتی بر روی آیکن بزرگ در studyMenu کلیک میشود، این متد کال میشود
     */
    private void studyMenuOnBigIconClick() {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);

        startUnit(currentUnit);
    }

    /**
     * زمانی که StudyMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onStudyMenuClosed(boolean sectionExited) {
        studyMenu = null;

        if (!sectionExited) {
            new GridMenu().open();
        }
    }

    ////////////////////// GRID MENU //////////////////////////////

    /**
     * زمانی که GridMenu باز میشود این متد کال میشود
     */
    private void onGridMenuOpened() {
        if (gridOpenedByRemus) {
            onGridMenuOpenedByRemus();
        } else {
            onGridMenuOpenedNormally();
        }
        gridOpenedByRemus = false;
    }

    /**
     * زمانی که GridMenu به صورت عادی و بدون استفاده از remus باز میشود این متد کال میشود
     */
    private void onGridMenuOpenedNormally() {
        // starbar
        gridMenu.resetStarBar(currentUnits.size());
        gridMenu.showStarBar();
        gridMenu.setStarBarColors(starColors);

        // grid
        List<String> unitIcons = new ArrayList<>();
        for (UnitEntity unitEntity : currentUnits) {
            unitIcons.add(getStudyUnitIconPath(unitEntity.getIcon()));
        }
        gridMenu.resetGrid(unitIcons);

        // rectbar
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        int totalUnitsCount = doOnIOThread(() -> database.unitListDAO().getUnitCountByListId(activeList)).intValue();
        int rectCount = totalUnitsCount / (sessionUnitCount * 7);
        gridMenu.resetRectBar(rectCount);

        // presenter
        int completedUnitsCount = doOnIOThread(() -> database.userActivityDAO()
                .getLastUserActivityStepInList(currentUserId, activeList)).intValue();
        int firstUnitStepOfToday = completedUnitsCount - sessionUnitCount;
        boolean newLevelReached = firstUnitStepOfToday < rectCount && rectCount < completedUnitsCount;
        gridMenu.movedToGridMenuForFirstTimeWithoutRemus(newLevelReached, true, rectCount,
                Collections.nCopies(completedUnitsCount / (sessionUnitCount * 7),
                        rectColors.get(new Random().nextInt(rectColors.size()))));
    }

    /**
     * زمانی که GridMenu با استفاده از remus باز میشود این متد کال میشود
     */
    private void onGridMenuOpenedByRemus() {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager()
                .getActiveStudyList(currentUserId);
        preferencesManager.getUnitExtraDataManager()
                .setWorkDayCompleted(currentUserId, activeList, true);

        List<String> unitIcons = new ArrayList<>();
        for (UnitEntity unitEntity : currentUnits) {
            unitIcons.add(getStudyUnitIconPath(unitEntity.getIcon()));
        }
        gridMenu.resetGrid(unitIcons);
        gridMenu.showGrid();

        gridMenu.showPlayZoneBox();
    }

    /**
     * وقتی بر روی آیکن کوچک در gridMenu کلیک میشود، این متد کال میشود
     */
    private void gridMenuOnSmallIconClick(int index) {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                .getCurrentStudyUnitIndex(currentUserId, activeList);

        currentUnit = currentUnits.get(index);

        startUnit(currentUnit);
    }

    /**
     * وقتی بر روی جعبه بخش بازی ها در gridMenu کلیک میشود، این متد کال میشود
     */
    private void gridMenuOnPlayZoneBoxClick() {
        new PlayZoneMenu().open();
    }

    /**
     * وقتی بر روی دکمه گرید بعدی در gridMenu کلیک میشود، این متد کال میشود
     */
    private void gridMenuOnNextButtonClicked() {
        int x = 12;
    }

    /**
     * وقتی بر روی دکمه گرید قبلی در gridMenu کلیک میشود، این متد کال میشود
     */
    private void gridMenuOnPrevButtonClicked() {
        int x = 12;
    }

    /**
     * وقتی از بخش بازی ها با استفاده از دکمه ی بازگشت به گرید منو برمیگردیم، این متد کال میشود
     */
    private void onBackToGridMenuFromPlayZoneMenu() {
        gridMenu.returnedFromPlayZoneMenu();
    }

    /**
     * زمانی که GridMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onGridMenuClosed(boolean sectionExited) {
        gridMenu = null;
    }

    ////////////////////// PLAYZONE ///////////////////////////

    public void onBackToPlayZoneMenu(String thumbnail) {
        if (thumbnail != null) {
            playZoneMenu.animateMediaThumbnailOn(thumbnail,
                    rectColors.get(new Random().nextInt(rectColors.size())));
        }
    }

    /**
     * زمانی که PlayZoneMenu باز میشود این متد کال میشود
     */
    private void onPlayZoneMenuOpened() {
        List<ListEntity> playZoneLists = doOnIOThread(() -> database.listDAO().getPlayZoneLists());
        List<String> listenedStories = preferencesManager.getUnitExtraDataManager()
                .getListenedStories();
        playZoneUnits = doOnIOThread(() -> database.unitListDAO().getPlayZoneUnits(playZoneLists.get(0).getId()));
        List<String> unitIcons = new ArrayList<>();
        for (UnitEntity unit : playZoneUnits) {
            if (unit.getTarget().equals("OC_BedtimeStory")) {
                preferencesManager.getUnitExtraDataManager().addListenedStory(unit.getId());
            }
            unitIcons.add(getPlayZoneUnitIconPath(unit.getIcon()));
        }

        playZoneMenu.createCircleButtons(unitIcons);

        playZoneMedias = preferencesManager.getPlayZoneMediaManager().getAllPlayZoneMedias();
        List<String> mediaThumbnails = new ArrayList<>();
        for (HashMap<String, String> entry : playZoneMedias) {
            mediaThumbnails.add(entry.get("thumbnail"));
        }
        playZoneMenu.loadMediaThumbnails(mediaThumbnails, rectColors);

        playZoneMenu.intro();
    }

    /**
     * وقتی بر روی دکمه دایره شکل در playZoneMenu کلیک میشود، این متد کال میشود
     */
    private void playZoneMenuOnCircleButtonClick(int index) {
        UnitEntity clickedUnit = playZoneUnits.get(index);
        if (clickedUnit.getTarget().equals("OC_Library")) {
            new LibraryMenu().open();
        } else {
            startUnit(clickedUnit);
        }
    }

    /**
     * وقتی بر روی تصویر کوچکِ مدیا ها در playZoneMenu کلیک میشود، این متد کال میشود
     */
    private void playZoneMenuOnMediaThumbnailClick(int index) {
        HashMap<String, String> media = playZoneMedias.get(index);
        playZoneMenu.playMedia(Integer.parseInt(media.get("type")), media, index);
    }

    /**
     *  وقتی بر روی دکمه x مدیا ها در playZoneMenu کلیک میشود، این متد کال میشود
     */
    private void playZoneMenuOnMediaDeleteButtonClick(int index) {
        playZoneMenu.deleteMediaThumbnail(index);
        HashMap<String, String> media = playZoneMedias.get(index);
        int mediaType = Integer.parseInt(media.get("type"));
        if (mediaType == PlayZoneMediaUtils.MEDIA_VIDEO) {
            PlayZoneMediaUtils.deleteMediaFile(mediaType,
                    media.get("doodle"), media.get("thumbnail"));
        } else if (mediaType == PlayZoneMediaUtils.MEDIA_DOODLE) {
            PlayZoneMediaUtils.deleteMediaFile(mediaType,
                    media.get("video"), media.get("thumbnail"));
        } else {
            PlayZoneMediaUtils.deleteMediaFile(mediaType,
                    null, media.get("thumbnail"));
        }
    }

    /**
     * زمانی که PlayZoneMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onPlayZoneMenuClosed(boolean sectionExited) {
        playZoneMenu = null;
    }

    ////////////////////// LIBRARY ////////////////////////////

    /**
     * زمانی که LibraryMenu باز میشود این متد کال میشود
     */
    private void onLibraryMenuOpened() {
        List<ListEntity> libraryLists = doOnIOThread(() -> database.listDAO().getLibraryLists());
        libraryUnitsLevelOne = doOnIOThread(() -> database.unitListDAO()
                .getLibraryUnits(libraryLists.get(0).getId(), 1));
        libraryUnitsLevelTwo = doOnIOThread(() -> database.unitListDAO()
                .getLibraryUnits(libraryLists.get(0).getId(), 2));
        libraryUnitsLevelThree = doOnIOThread(() -> database.unitListDAO()
                .getLibraryUnits(libraryLists.get(0).getId(), 3));
        List<String> libraryUnitsLevelOneIcons = new ArrayList<>();
        List<String> libraryUnitsLevelTwoIcons = new ArrayList<>();
        List<String> libraryUnitsLevelThreeIcons = new ArrayList<>();
        for (UnitEntity unitEntity : libraryUnitsLevelOne) {
            libraryUnitsLevelOneIcons.add(getLibraryUnitIconPath(unitEntity.getIcon()));
        }
        for (UnitEntity unitEntity : libraryUnitsLevelTwo) {
            libraryUnitsLevelTwoIcons.add(getLibraryUnitIconPath(unitEntity.getIcon()));
        }
        for (UnitEntity unitEntity : libraryUnitsLevelThree) {
            libraryUnitsLevelThreeIcons.add(getLibraryUnitIconPath(unitEntity.getIcon()));
        }

        libraryMenu.createBookIcons(libraryUnitsLevelOneIcons, 1);
        libraryMenu.createBookIcons(libraryUnitsLevelTwoIcons, 2);
        libraryMenu.createBookIcons(libraryUnitsLevelThreeIcons, 3);
    }

    private void libraryOnBookIconClick(int level, int iconIndex) {
        switch (level) {
            case 1:
                startUnit(libraryUnitsLevelOne.get(iconIndex));
                break;
            case 2:
                startUnit(libraryUnitsLevelTwo.get(iconIndex));
                break;
            case 3:
                startUnit(libraryUnitsLevelThree.get(iconIndex));
                break;
        }
    }

    /**
     * زمانی که LibraryMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onLibraryMenuClosed(boolean sectionExited) {
        libraryMenu = null;
    }

    ////////////////////// List ////////////////////////////

    /**
     * زمانی که ListMenu باز میشود این متد کال میشود
     */
    private void onListMenuOpened() {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        Map<Long, ListStatusEntity> studyLists = unitManager.getStudyListsWithProgress(currentUserId);
        for (Map.Entry<Long, ListStatusEntity> entry : studyLists.entrySet()) {
            long listId = entry.getKey();
            // TODO list name is hard coded
            String listName = doOnIOThread(() -> database.listDAO().getListNameById(listId));
            if (listName.equals("danak1.xml")) {
                listName = "داناک ۱";
            } else if (listName.equals("danak2.xml")) {
                listName = "داناک ۲";
            }
            // end
            listMenu.createGroup(listId, listName);
            switch (entry.getValue()) {
                case NOT_YET_STARTED:
                    listMenu.createButton(listId, IListMenu.Command.START);
                    break;
                case STARTED:
                    listMenu.createButton(listId, IListMenu.Command.START_OVER);
                    listMenu.createButton(listId, IListMenu.Command.CONTINUE);
                    break;
                case COMPLETED:
                    listMenu.createButton(listId, IListMenu.Command.START_OVER);
                    break;
            }
        }
        listMenu.refreshGroups();
    }

    private void listOnButtonClick(long listId, IListMenu.Command command) {
        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        preferencesManager.getUnitExtraDataManager().setActiveStudyList(currentUserId, listId);

        switch (command) {
            case START:
                currentUnits = doOnIOThread(() -> database.unitListDAO()
                        .getStudyUnits(listId, 1, sessionUnitCount));
                preferencesManager.getUnitExtraDataManager()
                        .setCurrentStudyUnitIndex(currentUserId, listId, 1);
                break;
            case CONTINUE:
                int lastCompletedUnitStep = doOnIOThread(() -> database.userActivityDAO().getLastUserActivityStepInList(currentUserId, listId)).intValue();
                int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                        .getCurrentStudyUnitIndex(currentUserId, listId);

                if (DayHelper.getCurrentDay() <= preferencesManager.getUnitExtraDataManager()
                        .getLastWorkDay(currentUserId, listId)) {
                    currentUnits = doOnIOThread(() -> database.unitListDAO()
                            .getStudyUnits(listId,
                            lastCompletedUnitStep - (currentStudyUnitIndex - 1),
                                    sessionUnitCount));
                } else {
                    currentUnits = doOnIOThread(() -> database.unitListDAO()
                            .getStudyUnits(listId,
                            lastCompletedUnitStep + 1,
                                    sessionUnitCount));
                    preferencesManager.getUnitExtraDataManager()
                            .setCurrentStudyUnitIndex(currentUserId, listId, 1);
                }
                break;
            case START_OVER:
                // TODO: confirmation dialog?
                currentUnits = doOnIOThread(() -> database.unitListDAO()
                        .getStudyUnits(listId, 1, sessionUnitCount));
                preferencesManager.getUnitExtraDataManager()
                        .setCurrentStudyUnitIndex(currentUserId, listId, 1);
                break;
        }

        listMenu.close(() -> onListMenuClosed(false));
    }

     /**
     * زمانی که ListMenu بسته میشود این متد کال میشود
     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
     */
    private void onListMenuClosed(boolean sectionExited) {
        listMenu = null;

        if (!sectionExited) {
            new SplashScreenMenu().open();
        }
    }

    ////////////////////// SECRET DIALOG //////////////////////////////

    private boolean gridOpenedByRemus;

    /**
     * زمانی که کاربر پسوردی را در secret dialog وارد میکند این متد کال میشود
     * @param password پسوردی که کاربر وارد کرده است
     */
    private void onPasswordEnter(String password) {
        switch (password) {
            case "remus":
                if (BuildConfig.FLAVOR.toLowerCase().contains("instructor")) {
                    gridOpenedByRemus = true;
                    new GridMenu().open();
                }
                break;
            case "sumer":
                new ListMenu().open();
                break;
        }
    }

    //////////////////// UNIT /////////////////////////////////

    public void unitCompleted(OBSectionController sectionController) {
        int starColor = starColors.get(currentUnits.indexOf(currentUnit));

        try {
            sectionController.displayAward2(starColor);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(!sectionController._aborting)
            sectionController.exitEvent();

        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        long lastStep = Math.max(doOnIOThread(() -> database.userActivityDAO()
                .getLastUserActivityStepInList(currentUserId, activeList)), 1);
        long unitListId = doOnIOThread(() -> database.unitListDAO()
                .getUnitList(activeList, lastStep + 1).getId());

        doOnIOThread(() -> database.userActivityDAO().setUserActivity(new UserActivityEntity(currentUserId, unitListId,
                System.currentTimeMillis(), false)));

        boolean isWorkDayCompleted = preferencesManager.getUnitExtraDataManager()
                .isWorkDayCompleted(currentUserId, activeList);
        if (isWorkDayCompleted) {
            if (gridMenu != null)
                gridMenu.animateStarToSmallIcon(currentUnits.indexOf(currentUnit), starColor);
        } else {
            if (studyMenu != null) {
                studyMenu.animateStarToPosition(currentUnits.indexOf(currentUnit), starColor);

                int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                        .getCurrentStudyUnitIndex(currentUserId, activeList);
                if (currentStudyUnitIndex >= currentUnits.size()) {
                    studyMenu.close(() -> onStudyMenuClosed(false));

                    preferencesManager.getUnitExtraDataManager()
                            .setWorkDayCompleted(currentUserId, activeList, true);
                } else {
                    preferencesManager.getUnitExtraDataManager()
                            .setCurrentStudyUnitIndex(
                                    currentUserId, activeList, currentStudyUnitIndex + 1);

                    goToNextStudyUnit();
                }
            }
        }
    }

    private void startUnit(final UnitEntity unit) {
        final String lastAppCode = KCIS_ConfigManager.getInstance().getCurrentActivityFolder();
        new OBRunnableSyncUI()
        {
            @Override
            public void ex ()
            {
                String lang = KCIS_ConfigManager.getInstance().getCurrentLanguage();

                try {
                    KCIS_ConfigManager.getInstance().updateConfigPaths(
                            unit.getConfig(), false, "fa");
                    if(MainViewController().pushViewControllerWithNameConfig(
                            unit.getTarget(), unit.getConfig(),
                            true,true,unit.getParams())) {
                        if (KCIS_ConfigManager.getInstance().isDebugEnabled()) {
                            OBSystemsManager.sharedManager.setCurrentUnit(
                                    unit.getId());
                        }
                        // todo
//                        startUnitInstanceTimeout(currentUnitInstance);
//                        openingCallback.run(currentUnitInstance, true);
                    }
                    else
                    {
                        if (KCIS_ConfigManager.getInstance().isDebugEnabled()) {
                            Toast.makeText(MainActivity.mainActivity, unit.getTarget() + " hasn't been converted to Android yet.", Toast.LENGTH_LONG).show();
                        }
                        KCIS_ConfigManager.getInstance().updateConfigPaths(lastAppCode, false, lang);

                        // todo
//                        openingCallback.run(currentUnitInstance, false);
//                        signalUnitSucceeded();
//                        closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);
                    }
                }
                catch (Exception ex)
                {
                    if (KCIS_ConfigManager.getInstance().isDebugEnabled()) {
                        Toast.makeText(MainActivity.mainActivity, unit.getTarget() + " failed to open.", Toast.LENGTH_LONG).show();
                    }
                    Logger logger = Logger.getAnonymousLogger();
                    logger.log(Level.SEVERE, "Error in runOnMainThread", ex);

                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    ex.printStackTrace(pw);

                    KCIS_ConfigManager.getInstance().updateConfigPaths(lastAppCode, false, lang);

                    // todo
//                    openingCallback.run(currentUnitInstance, false);
//                    signalUnitSucceeded();
//                    closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);
                }
            }
        }.run();
    }

    private void goToNextStudyUnit() {
        if (studyMenu == null)
            return;

        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
                .getCurrentStudyUnitIndex(currentUserId, activeList);

        studyMenu.setBottomRightLabel(currentStudyUnitIndex + " از " + currentUnits.size());

        currentUnit = currentUnits.get(currentStudyUnitIndex - 1);
        String unitIcon = getStudyUnitIconPath(currentUnit.getIcon());

        int completedUnitsCount = doOnIOThread(() -> database.userActivityDAO()
                .getLastUserActivityStepInList(currentUserId, activeList)).intValue();
        if (completedUnitsCount >= sessionUnitCount * 4 && currentStudyUnitIndex == 1) {
            studyMenu.sayGreetingAndDay(unitIcon);
        } else if (completedUnitsCount >= sessionUnitCount * 4 && currentStudyUnitIndex > 1) {
            studyMenu.animateBigIcon(unitIcon, true);
            studyMenu.sayTouchTheBigButton();
        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 1) {
            studyMenu.sayIntroDialog(unitIcon);
        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 2) {
            studyMenu.sayNowTouchThisBigButton(unitIcon);
        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 3) {
            studyMenu.animateBigIcon(unitIcon, true);
            studyMenu.sayLetsSeeWhatsNext();
        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 4) {
            studyMenu.animateBigIcon(unitIcon, true);
            studyMenu.sayYouKnowWhatToDo();
        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex > 4) {
            studyMenu.animateBigIcon(unitIcon, true);
            studyMenu.sayTouchTheBigButton();
        }
    }

    private String getStudyUnitIconPath(String icon) {
        return "masterlists/community_fa/icons/" + icon + ".png";
    }

    private String getPlayZoneUnitIconPath(String icon) {
        return "masterlists/playzone_fa/icons/" + icon + ".png";
    }

    private String getLibraryUnitIconPath(String icon) {
        return "masterlists/library_fa/icons/" + icon + ".png";
    }
}
