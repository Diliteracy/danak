//package org.onebillion.onecourse.mainui.controller;
//
//import static org.keepchildreninschool.core.cache.PlayZoneMediaManager.MEDIA_DOODLE;
//import static org.keepchildreninschool.core.cache.PlayZoneMediaManager.MEDIA_VIDEO;
//import static org.keepchildreninschool.core.database.entity.ListStatusEntity.COMPLETED;
//import static org.keepchildreninschool.core.RxThreadUtils.doOnIoThread;
//
//import android.os.Handler;
//import android.widget.Toast;
//
//import org.apache.commons.lang3.StringUtils;
//import org.keepchildreninschool.core.cache.PreferencesManager;
//import org.keepchildreninschool.core.database.ApplicationDatabase;
//import org.keepchildreninschool.core.database.entity.ListEntity;
//import org.keepchildreninschool.core.database.entity.ListStatusEntity;
//import org.keepchildreninschool.core.database.entity.UnitEntity;
//import org.keepchildreninschool.core.database.entity.UserActivityEntity;
//import org.keepchildreninschool.core.database.entity.UserEntity;
//import org.keepchildreninschool.core.date.DayHelper;
//import org.onebillion.controller.OBMainViewController;
//import org.onebillion.controller.OBSectionController;
//import org.onebillion.onecourse.IMenu;
//import org.onebillion.onecourse.MainActivity;
//import org.onebillion.onecourse.core.manager.unit.UnitManager;
//import org.onebillion.onecourse.core.manager.user.UserManager;
//import org.onebillion.onecourse.mainui.menu.AboutUsMenu;
//import org.onebillion.onecourse.mainui.menu.DisallowHourMenu;
//import org.onebillion.onecourse.mainui.menu.GridMenu;
//import org.onebillion.onecourse.mainui.menu.IAboutUsMenu;
//import org.onebillion.onecourse.mainui.menu.IDisallowHourMenu;
//import org.onebillion.onecourse.mainui.menu.IGridMenu;
//import org.onebillion.onecourse.mainui.menu.ILibraryMenu;
//import org.onebillion.onecourse.mainui.menu.IListMenu;
//import org.onebillion.onecourse.mainui.menu.ILowBatteryMenu;
//import org.onebillion.onecourse.mainui.menu.IPlayZoneMenu;
//import org.onebillion.onecourse.mainui.menu.ISplashScreenMenu;
//import org.onebillion.onecourse.mainui.menu.IStudyMenu;
//import org.onebillion.onecourse.mainui.menu.IUserMenu;
//import org.onebillion.onecourse.mainui.menu.LibraryMenu;
//import org.onebillion.onecourse.mainui.menu.ListMenu;
//import org.onebillion.onecourse.mainui.menu.LowBatteryMenu;
//import org.onebillion.onecourse.mainui.menu.PlayZoneMenu;
//import org.onebillion.onecourse.mainui.menu.SplashScreenMenu;
//import org.onebillion.onecourse.mainui.menu.StudyMenu;
//import org.onebillion.onecourse.mainui.menu.UserMenu;
//import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils;
//import org.onebillion.thread.OBRunnableSyncUI;
//import org.onebillion.utils.ConfigManager;
//import org.onebillion.utils.OBSystemsManager;
//import org.onebillion.utils.OBUtils;
//
//import java.io.PrintWriter;
//import java.io.StringWriter;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.Random;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicBoolean;
//import java.util.logging.Level;
//import java.util.logging.Logger;
//
//import javax.inject.Inject;
//
//import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.disposables.Disposable;
//import io.reactivex.rxjava3.schedulers.Schedulers;
//
//public class SessionController {
//
//    private static final SessionController instance = new SessionController();
//
//    public static SessionController getInstance() {
//        return instance;
//    }
//
//    private final AtomicBoolean initialized;
//    private final List<Integer> starColors = new ArrayList<>();
//    private final List<Integer> rectColors = new ArrayList<>();
//    private final UnitManager unitManager;
//    private final UserManager userManager;
//    private final ApplicationDatabase database;
//    private final PreferencesManager preferencesManager;
//
//    // current session fields
//    private int sessionUnitCount = 15;
//    private List<UnitEntity> currentUnits = new ArrayList<>();
//    private UnitEntity currentUnit;
//    private List<UnitEntity> playZoneUnits;
//    private List<List<UnitEntity>> libraryUnits = new ArrayList<>();
//    private Disposable disallowHourObservable;
//    private long lastActiveUserId = -1;
//    private boolean isInExplorerMode = false;
//    private int currentExplorerModePage = 1;
//    private int nightModeStartHour, nightModeEndHour;
//
//    private ISplashScreenMenu splashScreenMenu;
//    private IStudyMenu studyMenu;
//    private IGridMenu gridMenu;
//    private IDisallowHourMenu disallowHourMenu;
//    private ILowBatteryMenu lowBatteryMenu;
//    private IPlayZoneMenu playZoneMenu;
//    private ILibraryMenu libraryMenu;
//    private IListMenu listMenu;
//    private IUserMenu userMenu;
//    private IAboutUsMenu aboutUsMenu;
//    private OBSectionController currentSection;
//
//    private SessionController() {
//        initialized = new AtomicBoolean(false);
//        unitManager = new UnitManager(
//                ApplicationDatabase.getInstance(MainActivity.mainActivity), null);
//        preferencesManager = PreferencesManager.getInstance();
//        this.database = ApplicationDatabase.getInstance(MainActivity.mainActivity);
//        this.userManager = new UserManager(preferencesManager, database);
//    }
//
//    public void initialize() {
//        if (initialized.get())
//            return;
//
//        // now we are initialized
//        initialized.set(true);
//
//        // show about us menu
//        if (preferencesManager.getUnitExtraDataManager().shouldShowAboutUs()) {
//            new AboutUsMenu().open(0, null);
//            preferencesManager.getUnitExtraDataManager().setShouldShowAboutUs(false);
//            return;
//        }
//
//        setupSession();
//    }
//
//    private void setupSession() {
//        // convert rect colors
//        for (String s : ConfigManager.getInstance().getRectColors()) {
//            rectColors.add(OBUtils.getInstance().colorFromRGBString(s));
//        }
//
//        // setup disallow hour menu
//        disallowHourObservable = Observable
//                .interval(0, 1, TimeUnit.MINUTES)
//                .subscribeOn(Schedulers.newThread())
//                .observeOn(AndroidSchedulers.mainThread())
//                .doOnNext((ignored) -> {
//                    nightModeStartHour = ConfigManager.getInstance().getNightModeStartHour();
//                    nightModeEndHour = ConfigManager.getInstance().getNightModeEndHour();
//                    boolean isTimeInNightHours = DayHelper.isCurrentTimeBetweenDisallowHours(
//                            nightModeStartHour, nightModeEndHour);
//                    if (isTimeInNightHours && !(currentSection instanceof IDisallowHourMenu) && currentSection instanceof IMenu) {
//                        cleanUpAllSections();
//                        new DisallowHourMenu().open(0,
//                                "presenterName=" + getPresenterNameOfActiveList());
//                    } else if (!isTimeInNightHours && currentSection instanceof IDisallowHourMenu) {
//                        cleanUpAllSections();
//                        showProperMenu();
//                    }
//                })
//                .subscribe();
//
//        // choose user
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        if (currentUserId == -1) {
//            currentUserId = doOnIoThread(() ->
//                    database.userDAO().createUser(new UserEntity("کاربر", "پیش‌فرض")));
//            preferencesManager.getUnitExtraDataManager().setCurrentUser(currentUserId);
//        }
//        long finalCurrentUserId = currentUserId;
////        UserEntity userEntity = doOnIoThread(() ->
////                database.userDAO().getUser(finalCurrentUserId));
//        UserEntity userEntity = null;
//        if (userEntity.getFirstName().equals("danak") &&
//                userEntity.getLastName().equals("user")) {
//            userEntity.setFirstName("کاربر");
//            userEntity.setLastName("پیش‌فرض");
//            doOnIoThread(() -> database.userDAO().updateUser(userEntity));
//        }
//        OBMainViewController.getInstance().setBottomLeftLabel(userEntity.toString());
//
//        // choose list
//        long listId = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
//        if (listId == -1) {
//            new ListMenu().open(0, null);
//            return;
//        }
//
//        // set list information in status label
//        updateListStatusLabel();
//
//        chooseUnits();
//
//        onBatteryStatusReceived();
//    }
//
//    /**
//     * با اجرای هر منو و یا یونیت بلافاصله این متد کال میشود.
//     * در این متد میتوانیم مطمعن باشیم که منو و یا یونیت ما در حال اجرا است.
//     *
//     * @param section منو یا یونیتی که اجرا شده است
//     */
//    public void onSectionStarted(OBSectionController section) {
//        currentSection = section;
//
//        OBMainViewController.getInstance()
//                .setBottomLeftLabelVisibility(section instanceof ISplashScreenMenu
//                        || section instanceof IStudyMenu
//                        || section instanceof IGridMenu
//                        || section instanceof IListMenu);
//
//        if (section instanceof IStudyMenu) {
//            studyMenu = (IStudyMenu) section;
//            studyMenu.setOnBigIconClickListener(this::studyMenuOnBigIconClick);
//            studyMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
//            onStudyMenuOpened();
//        } else if (section instanceof ISplashScreenMenu) {
//            splashScreenMenu = (ISplashScreenMenu) section;
//            splashScreenMenu.setOnClickListener(this::onSplashScreenClick);
//            splashScreenMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
//            onSplashScreenMenuOpened();
//        } else if (section instanceof IGridMenu) {
//            gridMenu = (IGridMenu) section;
//            gridMenu.setOnSmallIconClickListener(this::gridMenuOnSmallIconClick);
//            gridMenu.setPlayZoneBoxClickListener(this::gridMenuOnPlayZoneBoxClick);
//            gridMenu.setOnNextGridButtonClickListener(this::gridMenuOnNextButtonClicked);
//            gridMenu.setOnPreviousGridButtonClickListener(this::gridMenuOnPrevButtonClicked);
//            gridMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
//            onGridMenuOpened();
//        } else if (section instanceof IPlayZoneMenu) {
//            playZoneMenu = (IPlayZoneMenu) section;
//            playZoneMenu.setOnCircleButtonClickEventListener(this::playZoneMenuOnCircleButtonClick);
//            playZoneMenu.setOnMediaThumbnailClickEventListener(this::playZoneMenuOnMediaThumbnailClick);
//            playZoneMenu.setOnMediaDeleteButtonClickEventListener(this::playZoneMenuOnMediaDeleteButtonClick);
//            onPlayZoneMenuOpened();
//        } else if (section instanceof ILibraryMenu) {
//            libraryMenu = (ILibraryMenu) section;
//            libraryMenu.setOnBookIconClickEventListener(this::libraryOnBookIconClick);
//            onLibraryMenuOpened();
//        } else if (section instanceof IListMenu) {
//            listMenu = (IListMenu) section;
//            listMenu.setOnButtonClickListener(this::listOnButtonClick);
//            onListMenuOpened();
//        } else if (section instanceof IAboutUsMenu) {
//            aboutUsMenu = (IAboutUsMenu) section;
//            onAboutUsMenuOpened();
//        } else if (section instanceof IDisallowHourMenu) {
//            disallowHourMenu = (IDisallowHourMenu) section;
//            disallowHourMenu.getSecretDialog().setOnPasswordEnterListener(this::onPasswordEnter);
//            onDisallowHourMenuOpened();
//        } else if (section instanceof ILowBatteryMenu) {
//            lowBatteryMenu = (ILowBatteryMenu) section;
//            onLowBatteryMenuOpened();
//        }
//    }
//
//    public void onSectionStarted(String sectionName) {
//        if (sectionName.equals(UserMenu.ClassName)) {
//            userMenu = UserMenu.getInstance();
//            userMenu.setOnUserSelectListener(this::userMenuOnUserSelected);
//            userMenu.setOnSaveButtonClickListener(this::userMenuOnSaveButtonClicked);
//            onUserMenuOpened();
//        }
//    }
//
//    /**
//     * به محض خارج شدن از یک منو یا یونیت این متد کال میشود
//     *
//     * @param section منو یا یونیتی که از آن خارج شده ایم
//     */
//    public void onSectionExited(OBSectionController section) {
//        if (studyMenu != null && studyMenu.equals(section)) {
//            onStudyMenuClosed(true);
//        } else if (splashScreenMenu != null && splashScreenMenu.equals(section)) {
//            onSplashScreenMenuClosed(true);
//        } else if (gridMenu != null && gridMenu.equals(section)) {
//            onGridMenuClosed(true);
//        } else if (playZoneMenu != null && playZoneMenu.equals(section)) {
//            onPlayZoneMenuClosed(true);
//        } else if (libraryMenu != null && libraryMenu.equals(section)) {
//            onLibraryMenuClosed(true);
//        } else if (listMenu != null && listMenu.equals(section)) {
//            onListMenuClosed(true);
//        } else if (aboutUsMenu != null && aboutUsMenu.equals(section)) {
//            onAboutUsMenuClosed(true);
//        } else if (disallowHourMenu != null && disallowHourMenu.equals(section)) {
//            onDisallowHourMenuClosed(true);
//        } else if (lowBatteryMenu != null && lowBatteryMenu.equals(section)) {
//            onLowBatteryMenuClosed(true);
//        }
//    }
//
//    /**
//     * با تغییر وضعیت باتری این متد کال میشود
//     *
//     * @return true به معنی این است که باتری از حد مجاز کمتر است
//     */
//    public boolean onBatteryStatusReceived() {
//        // don't do anything if we are not initialized
//        if (!initialized.get()) return false;
//
//        float level = OBSystemsManager.sharedManager.getBatteryLevel();
//
//        /* This value is used for not showing lowBatteryMenu while charging
//        Related issue : DAN-319
//        boolean isCharging = OBSystemsManager.sharedManager.isBatteryCharging();
//        */
//
//        // battery is good enough
//        if (level >= ConfigManager.getInstance().getEnoughBatteryLevel()) {
//            if (lowBatteryMenu != null) {
//                lowBatteryMenu.close(() -> onLowBatteryMenuClosed(false));
//            }
//            return false;
//        }
//
//        // low battery
//        if (level <= ConfigManager.getInstance().getLowBatteryLevel() && lowBatteryMenu == null && currentSection instanceof IMenu) {
//            // تمام لایه های زیرین باید حذف بشن
//            cleanUpAllSections();
//
//            // نمایش منو
//            new LowBatteryMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//            return true;
//        }
//        return true;
//    }
//
//    /**
//     * وقتی بر روی دکمه back زده میشود این متد کال میشود
//     *
//     * @param previousSection منو یا یونیتی که با استفاده از دکمه بازگشت از آن خارج شدیم
//     * @param currentSection  منو یا یونیتی فعلی
//     */
//    public void onBackButtonClicked(OBSectionController previousSection,
//                                    OBSectionController currentSection) {
//        // if it's night time just show the proper menu
//        boolean isTimeInNightHours = DayHelper.isCurrentTimeBetweenDisallowHours(
//                nightModeStartHour, nightModeEndHour);
//        if (isTimeInNightHours && !disallowHourObservable.isDisposed()) {
//            cleanUpAllSections();
//            new DisallowHourMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//            return;
//        }
//
//        if (previousSection instanceof IPlayZoneMenu && currentSection instanceof IGridMenu) {
//            onBackToGridMenuFromPlayZoneMenu();
//            this.currentSection = currentSection;
//        } else if (currentSection instanceof IGridMenu) {
//            gridMenu.makeMenuClickable();
//        }
//    }
//
//    public void onBackButtonClicked(String previousSectionName) {
//        if (previousSectionName.equals(UserMenu.ClassName)) {
//            userMenu.close(this::onUserMenuClosed);
//        }
//
//        // if it's night time show the proper menu
//        boolean isTimeInNightHours = DayHelper.isCurrentTimeBetweenDisallowHours(
//                nightModeStartHour, nightModeEndHour);
//        if (isTimeInNightHours && !disallowHourObservable.isDisposed()) {
//            cleanUpAllSections();
//            new DisallowHourMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//        }
//    }
//
//    public void onSectionPopped(OBSectionController section) {
//        OBMainViewController.getInstance()
//                .setBottomLeftLabelVisibility(section instanceof ISplashScreenMenu
//                        || section instanceof IStudyMenu
//                        || section instanceof IGridMenu
//                        || section instanceof IListMenu);
//    }
//
//    ////////////////////// SPLASH SCREEN MENU //////////////////////
//
//    /**
//     * زمانی که SplashScreenMenu باز میشود این متد کال میشود
//     */
//    private void onSplashScreenMenuOpened() {
//        splashScreenMenu.sayTouchTheBigButton();
//    }
//
//    private void onSplashScreenClick() {
//        splashScreenMenu.close(() -> onSplashScreenMenuClosed(false));
//        new StudyMenu().open(0, "presenterName=" + getPresenterNameOfActiveList());
//    }
//
//    /**
//     * زمانی که SplashScreenMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onSplashScreenMenuClosed(boolean sectionExited) {
//        splashScreenMenu = null;
//    }
//
//    ////////////////////// LOW BATTERY MENU //////////////////////
//
//    /**
//     * زمانی که LowBatteryMenu باز میشود این متد کال میشود
//     */
//    private void onLowBatteryMenuOpened() {
//        boolean isCharging = OBSystemsManager.sharedManager.isBatteryCharging();
//        if (isCharging) {
//            lowBatteryMenu.showChargingCable();
//        } else {
//            lowBatteryMenu.showChargingCableWithPresenter();
//        }
//    }
//
//    /**
//     * زمانی که LowBatteryMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onLowBatteryMenuClosed(boolean sectionExited) {
//        lowBatteryMenu = null;
//    }
//
//    ////////////////////// DISALLOW HOUR MENU //////////////////////
//
//    /**
//     * زمانی که DisallowHourMenu باز میشود این متد کال میشود
//     */
//    private void onDisallowHourMenuOpened() {
//
//        disallowHourMenu.sayItsGettingLate();
//    }
//
//    /**
//     * زمانی که DisallowHourMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onDisallowHourMenuClosed(boolean sectionExited) {
//        disallowHourMenu = null;
//    }
//
//
//    ////////////////////// STUDY MENU ///////////////////////////
//
//    /**
//     * زمانی که StudyMenu باز میشود این متد کال میشود
//     */
//    private void onStudyMenuOpened() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
//        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
//                .getCurrentStudyUnitIndex(currentUserId, activeListId);
//
//        studyMenu.resetStarBar(currentUnits.size());
//        if (currentStudyUnitIndex > 1) {
//            studyMenu.setStarBarColors(getCorrectStarColors());
//            studyMenu.showStarBar();
//        }
//
//        showStudyUnit();
//    }
//
//    /**
//     * وقتی بر روی آیکن بزرگ در studyMenu کلیک میشود، این متد کال میشود
//     */
//    private void studyMenuOnBigIconClick() {
//        startUnit(currentUnit, true);
//    }
//
//    /**
//     * زمانی که StudyMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onStudyMenuClosed(boolean sectionExited) {
//        studyMenu = null;
//
//        if (!sectionExited) {
//            new GridMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//        }
//    }
//
//    ////////////////////// GRID MENU //////////////////////////////
//
//    /**
//     * زمانی که GridMenu باز میشود این متد کال میشود
//     */
//    private void onGridMenuOpened() {
//        if (isInExplorerMode) {
//            onGridMenuOpenedInExplorerMode();
//        } else if (gridOpenedByRemus) {
//            onGridMenuOpenedByRemus();
//        } else {
//            onGridMenuOpenedNormally();
//        }
//        gridOpenedByRemus = false;
//        isInExplorerMode = false;
//    }
//
//    /**
//     * زمانی که GridMenu به صورت عادی و بدون استفاده از remus باز میشود این متد کال میشود
//     */
//    private void onGridMenuOpenedNormally() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//        int lastCompletedStep = doOnIoThread(() -> database.userActivityDAO()
//                .getLastUserActivityStepInList(currentUserId, activeListId)).intValue();
//
//        // starbar
//        gridMenu.resetStarBar(currentUnits.size());
//        gridMenu.setStarBarColors(getCorrectStarColors());
//        gridMenu.showStarBar();
//
//        // grid
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unitEntity : currentUnits) {
//            unitIcons.add(getStudyUnitSmallIconPath(unitEntity.getIcon()));
//        }
//        gridMenu.resetGrid(unitIcons);
//
//        // rectbar
//        int totalUnitsCount = doOnIoThread(() -> database.unitListDAO()
//                .getUnitCountByListId(activeListId)).intValue();
//        int rectCount = totalUnitsCount / (sessionUnitCount * 7);
//        gridMenu.resetRectBar(rectCount);
//
//        // presenter
//        int currentReachedLevel = lastCompletedStep / (sessionUnitCount * 7);
//        boolean newLevelReached = currentReachedLevel > preferencesManager.getUnitExtraDataManager()
//                .getLastReachedLevel(currentUserId, activeListId);
//        if (newLevelReached) {
//            preferencesManager.getUnitExtraDataManager()
//                    .setLastReachedLevel(currentUserId, activeListId, currentReachedLevel);
//        }
//        Random random = new Random();
//        List<Integer> rectBarColors = new ArrayList<>();
//        for (int i = 0; i < currentReachedLevel; i++) {
//            rectBarColors.add(rectColors.get(random.nextInt(rectColors.size())));
//        }
//        gridMenu.sayWorkDayCompleted(newLevelReached, true, rectCount, rectBarColors);
//    }
//
//    /**
//     * زمانی که GridMenu با استفاده از remus باز میشود این متد کال میشود
//     */
//    private void onGridMenuOpenedByRemus() {
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unitEntity : currentUnits) {
//            unitIcons.add(getStudyUnitSmallIconPath(unitEntity.getIcon()));
//        }
//        gridMenu.resetGrid(unitIcons);
//        gridMenu.showGrid();
//
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
//
//        List<Integer> completedUnitIndexes = preferencesManager.getUnitExtraDataManager()
//                .getCompletedGridMenuUnitIndexes(currentUserId, activeList);
//
//        if (completedUnitIndexes != null)
//            gridMenu.setIconsStarColor(completedUnitIndexes, starColors);
//
//        gridMenu.showPlayZoneBox();
//    }
//
//    private void onGridMenuOpenedInExplorerMode() {
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unitEntity : currentUnits) {
//            unitIcons.add(getStudyUnitSmallIconPath(unitEntity.getIcon()));
//        }
//        gridMenu.resetGrid(unitIcons);
//        gridMenu.showGrid();
//        gridMenu.showPlayZoneBox();
//
//        updateExplorerModeGridControls();
//    }
//
//    /**
//     * وقتی بر روی آیکن کوچک در gridMenu کلیک میشود، این متد کال میشود
//     */
//    private void gridMenuOnSmallIconClick(int index) {
//        currentUnit = currentUnits.get(index);
//        startUnit(currentUnit, false);
//    }
//
//    /**
//     * وقتی بر روی جعبه بخش بازی ها در gridMenu کلیک میشود، این متد کال میشود
//     */
//    private void gridMenuOnPlayZoneBoxClick() {
//        String parameters =
//                "menu_playzone/intro=true/first=true/presenterName=" + getPresenterNameOfActiveList();
//        new PlayZoneMenu().open(0, parameters);
//    }
//
//    /**
//     * وقتی بر روی دکمه گرید بعدی در gridMenu کلیک میشود، این متد کال میشود
//     */
//    private void gridMenuOnNextButtonClicked() {
//        currentExplorerModePage += 1;
//        updateExplorerModeGridControls();
//
//        chooseUnitsForExplorerMode(currentExplorerModePage);
//        gridMenu.hideGrid();
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unitEntity : currentUnits) {
//            unitIcons.add(getStudyUnitSmallIconPath(unitEntity.getIcon()));
//        }
//        gridMenu.resetGrid(unitIcons);
//        gridMenu.showGrid();
//    }
//
//    /**
//     * وقتی بر روی دکمه گرید قبلی در gridMenu کلیک میشود، این متد کال میشود
//     */
//    private void gridMenuOnPrevButtonClicked() {
//        currentExplorerModePage -= 1;
//        updateExplorerModeGridControls();
//
//        chooseUnitsForExplorerMode(currentExplorerModePage);
//        gridMenu.hideGrid();
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unitEntity : currentUnits) {
//            unitIcons.add(getStudyUnitSmallIconPath(unitEntity.getIcon()));
//        }
//        gridMenu.resetGrid(unitIcons);
//        gridMenu.showGrid();
//    }
//
//    private void updateExplorerModeGridControls() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//
//        int totalUnits = doOnIoThread(() -> database.unitListDAO()
//                .getUnitCountByListId(activeListId)).intValue();
//        int totalPages = (int) Math.ceil((float) totalUnits / sessionUnitCount);
//        if (currentExplorerModePage == 1) {
//            gridMenu.hidePreviousGridButton();
//        } else {
//            gridMenu.showPreviousGridButton();
//            gridMenu.makeMenuClickable();
//        }
//        if (currentExplorerModePage == totalPages) {
//            gridMenu.hideNextGridButton();
//        } else {
//            gridMenu.showNextGridButton();
//            gridMenu.makeMenuClickable();
//        }
//
//        gridMenu.setBottomRightLabel(String.format("صفحه‌ی %s از %s", currentExplorerModePage, totalPages));
//    }
//
//    /**
//     * وقتی از بخش بازی ها با استفاده از دکمه ی بازگشت به گرید منو برمیگردیم، این متد کال میشود
//     */
//    private void onBackToGridMenuFromPlayZoneMenu() {
//        gridMenu.sayReturnedFromPlayZoneMenu();
//    }
//
//    /**
//     * زمانی که GridMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onGridMenuClosed(boolean sectionExited) {
//        gridMenu = null;
//    }
//
//    ////////////////////// PLAYZONE ///////////////////////////
//
//    public void onBackToPlayZoneMenu(String thumbnail) {
//        if (thumbnail != null) {
//            playZoneMenu.animateMediaThumbnailOn(thumbnail,
//                    rectColors.get(new Random().nextInt(rectColors.size())));
//        }
//    }
//
//    /**
//     * زمانی که PlayZoneMenu باز میشود این متد کال میشود
//     */
//    private void onPlayZoneMenuOpened() {
//        List<ListEntity> playZoneLists = doOnIoThread(() -> database.listDAO().getPlayZoneLists());
//        playZoneUnits = doOnIoThread(() -> database.unitListDAO().getPlayZoneUnits(playZoneLists.get(0).getId()));
//        List<String> unitIcons = new ArrayList<>();
//        for (UnitEntity unit : playZoneUnits) {
//            unitIcons.add(getPlayZoneUnitIconPath(unit.getIcon()));
//        }
//
//        playZoneMenu.createCircleButtons(unitIcons);
//
//        List<HashMap<String, String>> playZoneMedias = preferencesManager.getPlayZoneMediaManager()
//                .getAllPlayZoneMedias();
//        List<String> mediaThumbnails = new ArrayList<>();
//        for (HashMap<String, String> entry : playZoneMedias) {
//            mediaThumbnails.add(entry.get("thumbnail"));
//        }
//        playZoneMenu.loadMediaThumbnails(mediaThumbnails, rectColors);
//
//        playZoneMenu.sayIntroduction();
//    }
//
//    /**
//     * وقتی بر روی دکمه دایره شکل در playZoneMenu کلیک میشود، این متد کال میشود
//     */
//    private void playZoneMenuOnCircleButtonClick(int index) {
//        UnitEntity clickedUnit = playZoneUnits.get(index);
//        if (clickedUnit.getTarget().equals("OC_Library")) {
//            new LibraryMenu().open(OBMainViewController.SHOW_TOP_LEFT_BUTTON, "library");
//        } else {
//            startUnit(clickedUnit, false);
//        }
//    }
//
//    /**
//     * وقتی بر روی تصویر کوچکِ مدیا ها در playZoneMenu کلیک میشود، این متد کال میشود
//     */
//    private void playZoneMenuOnMediaThumbnailClick(int index) {
//        List<HashMap<String, String>> playZoneMedias = preferencesManager.getPlayZoneMediaManager()
//                .getAllPlayZoneMedias();
//        HashMap<String, String> media = playZoneMedias.get(index);
//        playZoneMenu.playMedia(Integer.parseInt(media.get("type")), media, index);
//    }
//
//    /**
//     * وقتی بر روی دکمه x مدیا ها در playZoneMenu کلیک میشود، این متد کال میشود
//     */
//    private void playZoneMenuOnMediaDeleteButtonClick(int index) {
//        List<HashMap<String, String>> playZoneMedias = preferencesManager.getPlayZoneMediaManager()
//                .getAllPlayZoneMedias();
//        playZoneMenu.deleteMediaThumbnail(index);
//        HashMap<String, String> media = playZoneMedias.get(index);
//        preferencesManager.getPlayZoneMediaManager().deletePlayZoneMedia(media);
//        int mediaType = Integer.parseInt(media.get("type"));
//        if (mediaType == MEDIA_VIDEO) {
//            PlayZoneMediaUtils.deleteMediaFile(mediaType,
//                    media.get("doodle"), media.get("thumbnail"));
//        } else if (mediaType == MEDIA_DOODLE) {
//            PlayZoneMediaUtils.deleteMediaFile(mediaType,
//                    media.get("video"), media.get("thumbnail"));
//        } else {
//            PlayZoneMediaUtils.deleteMediaFile(mediaType,
//                    null, media.get("thumbnail"));
//        }
//    }
//
//    /**
//     * زمانی که PlayZoneMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onPlayZoneMenuClosed(boolean sectionExited) {
//        playZoneMenu = null;
//    }
//
//    ////////////////////// LIBRARY ////////////////////////////
//
//    /**
//     * زمانی که LibraryMenu باز میشود این متد کال میشود
//     */
//    private void onLibraryMenuOpened() {
//        List<ListEntity> libraryLists = doOnIoThread(() -> database.listDAO().getLibraryLists());
//        libraryUnits.add(doOnIoThread(() -> database.unitListDAO()
//                .getLibraryUnits(libraryLists.get(0).getId(), 1)));
//        libraryUnits.add(doOnIoThread(() -> database.unitListDAO()
//                .getLibraryUnits(libraryLists.get(0).getId(), 2)));
//        libraryUnits.add(doOnIoThread(() -> database.unitListDAO()
//                .getLibraryUnits(libraryLists.get(0).getId(), 3)));
//        List<List<String>> libraryUnitsIcons = new ArrayList<>();
//        for (List<UnitEntity> level : libraryUnits) {
//            List<String> icons = new ArrayList<>();
//            for (UnitEntity unitEntity : level) {
//                icons.add(getLibraryUnitIconPath(unitEntity.getIcon()));
//            }
//            libraryUnitsIcons.add(icons);
//        }
//
//        libraryMenu.createBookIcons(libraryUnitsIcons.get(0), 1);
//        libraryMenu.createBookIcons(libraryUnitsIcons.get(1), 2);
//        libraryMenu.createBookIcons(libraryUnitsIcons.get(2), 3);
//    }
//
//    private void libraryOnBookIconClick(int level, int iconIndex) {
//        // set currentUnit to null so that unitCompleted()
//        // only show a default color star and do nothing more.
//        currentUnit = null;
//        startUnit(libraryUnits.get(level - 1).get(iconIndex), false);
//    }
//
//    /**
//     * زمانی که LibraryMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onLibraryMenuClosed(boolean sectionExited) {
//        libraryMenu = null;
//    }
//
//    ////////////////////// List ////////////////////////////
//
//    /**
//     * زمانی که ListMenu باز میشود این متد کال میشود
//     */
//    private void onListMenuOpened() {
//
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        Map<Long, ListStatusEntity> studyLists = unitManager.getStudyListsWithProgress(currentUserId);
//        int maxOrder = doOnIoThread(() -> database.listDAO().getMaxListOrder());
//        for (int i = maxOrder; i > 0; i--) {
//            int order = i;
//            long listId = doOnIoThread(() -> database.listDAO().getStudyListIdByOrder(order));
//            if (listId == 0)
//                continue;
//            ListStatusEntity status = studyLists.get(listId);
//            String listName = doOnIoThread(() -> database.listDAO().getStudyListPersianNameByOrder(order));
//
//            listMenu.createGroup(listId, listName);
//            switch (Objects.requireNonNull(status)) {
//                case NOT_YET_STARTED:
//                    listMenu.createButton(listId, IListMenu.Command.START);
//                    break;
//                case STARTED:
//                    listMenu.createButton(listId, IListMenu.Command.START_OVER);
//                    listMenu.createButton(listId, IListMenu.Command.CONTINUE);
//                    break;
//                case COMPLETED:
//                    listMenu.createButton(listId, IListMenu.Command.START_OVER);
//                    break;
//            }
//        }
//        listMenu.refreshGroups();
//    }
//
//    private void listOnButtonClick(long listId, IListMenu.Command command) {
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        preferencesManager.getUnitExtraDataManager().setActiveStudyList(currentUserId, listId);
//        updateListStatusLabel();
//
//        if (command == IListMenu.Command.START_OVER) {
//            // TODO: confirmation dialog?
//            doOnIoThread(() -> database.userActivityDAO().clearUserActivity(currentUserId, listId));
//            preferencesManager.getUnitExtraDataManager()
//                    .setCurrentStudyUnitIndex(currentUserId, listId, 1);
//            preferencesManager.getUnitExtraDataManager()
//                    .setWorkDayCompleted(currentUserId, listId, false);
//        }
//
//        chooseUnits();
//
//        listMenu.close(() -> onListMenuClosed(false));
//    }
//
//    /**
//     * زمانی که ListMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onListMenuClosed(boolean sectionExited) {
//        listMenu = null;
//    }
//
//    /**
//     * Update list information in status label.
//     */
//    private void updateListStatusLabel() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        long listId = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
//
//        int completedUnitsCount =
//                doOnIoThread(() -> database.userActivityDAO()
//                        .getLastUserActivityStepInList(currentUserId, listId)).intValue();
//        int totalUnitsCount =
//                doOnIoThread(() -> database.unitListDAO()
//                        .getUnitDistinctCountByListId(listId)).intValue();
//        OBSystemsManager.sharedManager.setCurrentList(
//                doOnIoThread(() -> database.listDAO().getStudyListPersianNameById(listId)));
//        OBSystemsManager.sharedManager
//                .setCurrentListProgress(completedUnitsCount, totalUnitsCount);
//        OBSystemsManager.sharedManager
//                .setCurrentListProgressPercentage(completedUnitsCount, totalUnitsCount);
//        OBSystemsManager.sharedManager.refreshStatus();
//    }
//
//    ////////////////////// About Us ////////////////////////////
//
//    /**
//     * زمانی که AboutUsMenu باز میشود این متد کال میشود
//     */
//    private void onAboutUsMenuOpened() {
//        new Handler().postDelayed(() -> onAboutUsMenuClosed(false), 15000);
//    }
//
//    /**
//     * زمانی که AboutUsMenu بسته میشود این متد کال میشود
//     *
//     * @param sectionExited true نشان دهنده این است که منو توسط OC_SectionController بسته شده است
//     */
//    private void onAboutUsMenuClosed(boolean sectionExited) {
//        aboutUsMenu = null;
//
//        if (!sectionExited)
//            setupSession();
//    }
//
//    ////////////////////// User ////////////////////////////
//
//    /**
//     * زمانی که UserMenu باز میشود این متد کال میشود
//     */
//    private void onUserMenuOpened() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        lastActiveUserId = currentUserId;
//        userMenu.setBackButtonVisibility(currentUserId != -1);
//        userMenu.setUsers(userManager.getUsersWithActivness());
//    }
//
//    private void userMenuOnUserSelected(long userId) {
//        preferencesManager.getUnitExtraDataManager().setCurrentUser(userId);
//        userMenu.setUsers(userManager.getUsersWithActivness());
////        UserEntity userEntity = doOnIoThread(() -> database.userDAO().getUser(userId));
//        UserEntity userEntity = null;
//        OBMainViewController.getInstance().setBottomLeftLabel(userEntity.toString());
//    }
//
//    private void userMenuOnSaveButtonClicked(long userId, String firstName, String
//            lastName) {
//        if (firstName.length() == 0 || lastName.length() == 0) {
//            Toast.makeText(MainActivity.mainActivity,
//                    "نام و نام خانوادگی نباید خالی باشند.", Toast.LENGTH_LONG).show();
//            return;
//        }
//
//        boolean isUserExists =
//                doOnIoThread(() -> database.userDAO().isUserExists(firstName, lastName));
//        if (isUserExists) {
//            Toast.makeText(MainActivity.mainActivity,
//                    "نام و نام خانوادگی تکراری است.", Toast.LENGTH_LONG).show();
//            return;
//        }
//
//        if (userId == -1) {
//            UserEntity userEntity = new UserEntity(firstName, lastName);
//            long createdUserId = doOnIoThread(() ->
//                    database.userDAO().createUser(userEntity));
//            preferencesManager.getUnitExtraDataManager().setCurrentUser(createdUserId);
//            userMenu.setUsers(userManager.getUsersWithActivness());
//            Toast.makeText(MainActivity.mainActivity,
//                    "کاربر افزوده شد.", Toast.LENGTH_LONG).show();
//            OBMainViewController.getInstance().setBottomLeftLabel(userEntity.toString());
//        } else {
//            UserEntity userEntity = new UserEntity(userId, firstName, lastName);
//            doOnIoThread(() -> database.userDAO()
//                    .updateUser(userEntity));
//            userMenu.setUsers(userManager.getUsersWithActivness());
//            Toast.makeText(MainActivity.mainActivity,
//                    "کاربر ویرایش شد.", Toast.LENGTH_LONG).show();
//            OBMainViewController.getInstance().setBottomLeftLabel(userEntity.toString());
//        }
//    }
//
//    /**
//     * زمانی که UserMenu بسته میشود این متد کال میشود
//     */
//    private void onUserMenuClosed() {
//        userMenu = null;
//
//        // reset session if user changed
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        if (lastActiveUserId != currentUserId) {
//            cleanUpAllSections();
//            setupSession();
//        }
//    }
//
//    ////////////////////// SECRET DIALOG //////////////////////////////
//
//    private boolean gridOpenedByRemus;
//
//    /**
//     * زمانی که کاربر پسوردی را در secret dialog وارد میکند این متد کال میشود
//     *
//     * @param password پسوردی که کاربر وارد کرده است
//     */
//    private void onPasswordEnter(String password) {
//        if (password.startsWith("@") && !(currentSection instanceof IDisallowHourMenu)) {
//            UnitEntity unit = doOnIoThread(() ->
//                    database.unitDAO().getUnit(password.substring(1)), true);
//            if (unit == null) {
//                Toast.makeText(MainActivity.mainActivity,
//                        "یکانه‌ی مورد نظر یافت نشد.", Toast.LENGTH_LONG).show();
//                return;
//            }
//            // set currentUnit to null so that unitCompleted()
//            // only show a default color star and do nothing more.
//            currentUnit = null;
//            startUnit(unit, false);
//            return;
//        }
//        if (password.startsWith("explorer") && !(currentSection instanceof IDisallowHourMenu)) {
//            long currentUserId = preferencesManager.getUnitExtraDataManager()
//                    .getCurrentUser();
//            long activeListId = preferencesManager.getUnitExtraDataManager()
//                    .getActiveStudyList(currentUserId);
//            int totalUnits = doOnIoThread(() -> database.unitListDAO()
//                    .getUnitCountByListId(activeListId)).intValue();
//            int totalPages = (int) Math.ceil((float) totalUnits / sessionUnitCount);
//
//            if (!password.substring(8).isEmpty()
//                    && StringUtils.isNumeric(password.substring(8))
//                    && Integer.parseInt(password.substring(8)) > 0
//                    && Integer.parseInt(password.substring(8)) <= totalPages) {
//                currentExplorerModePage = Integer.parseInt(password.substring(8));
//            } else if (password.substring(8).isEmpty()) {
//                currentExplorerModePage = 1;
//            } else {
//                Toast.makeText(MainActivity.mainActivity, "صفحه‌ی مورد نظر یافت نشد.", Toast.LENGTH_LONG).show();
//                currentExplorerModePage = 1;
//            }
//
//            cleanUpAllSections();
//            chooseUnitsForExplorerMode(currentExplorerModePage);
//            isInExplorerMode = true;
//            new GridMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//            return;
//        }
//        if (password.startsWith("progress")) {
//            long currentUserId = preferencesManager.getUnitExtraDataManager()
//                    .getCurrentUser();
//            long listId = preferencesManager.getUnitExtraDataManager()
//                    .getActiveStudyList(currentUserId);
//
//            int totalUnitsCount =
//                    doOnIoThread(() -> database.unitListDAO()
//                            .getUnitDistinctCountByListId(listId)).intValue();
//
//            if (!password.substring(8).isEmpty()
//                    && StringUtils.isNumeric(password.substring(8))
//                    && Integer.parseInt(password.substring(8)) >= 0
//                    && Integer.parseInt(password.substring(8)) <= totalUnitsCount) {
//                doOnIoThread(() -> database.userActivityDAO()
//                        .clearUserActivity(currentUserId, listId));
//
//                if (Integer.parseInt(password.substring(8)) != 0) {
//                    long unitListId = doOnIoThread(() -> database.unitListDAO()
//                            .getUnitList(listId, Integer.parseInt(password.substring(8))).getId());
//                    doOnIoThread(() -> database.userActivityDAO()
//                            .setUserActivity(new UserActivityEntity(currentUserId, unitListId,
//                                    System.currentTimeMillis(), true)));
//                }
//
//                updateListStatusLabel();
//                chooseUnits();
//            } else {
//                Toast.makeText(MainActivity.mainActivity, "مقدار صحیح وارد کنید.",
//                        Toast.LENGTH_LONG).show();
//            }
//            return;
//        }
//        if (ConfigManager.getInstance().getOverviewPassword().equals(password)) {
//            if (!(currentSection instanceof IGridMenu)
//                    && !(currentSection instanceof IDisallowHourMenu)) {
//                long currentUserId = preferencesManager.getUnitExtraDataManager()
//                        .getCurrentUser();
//                long activeListId = preferencesManager.getUnitExtraDataManager()
//                        .getActiveStudyList(currentUserId);
//                preferencesManager.getUnitExtraDataManager()
//                        .setWorkDayCompleted(currentUserId, activeListId, true);
//                gridOpenedByRemus = true;
//                new GridMenu().open(0,
//                        "presenterName=" + getPresenterNameOfActiveList());
//            }
//        } else if (ConfigManager.getInstance().getReturnFromOverviewPassword().equals(password)) {
//            if (currentSection instanceof IGridMenu) {
//                long currentUserId = preferencesManager.getUnitExtraDataManager()
//                        .getCurrentUser();
//                long activeListId = preferencesManager.getUnitExtraDataManager()
//                        .getActiveStudyList(currentUserId);
//                preferencesManager.getUnitExtraDataManager()
//                        .setWorkDayCompleted(currentUserId, activeListId, false);
//                new SplashScreenMenu().open(0,
//                        "presenterName=" + getPresenterNameOfActiveList());
//            }
//        } else if (ConfigManager.getInstance().getListManagementPassword().equals(password)) {
//            if (!(currentSection instanceof IDisallowHourMenu)) {
//                int buttonFlags;
//                long currentUser = preferencesManager.getUnitExtraDataManager()
//                        .getCurrentUser();
//                long activeListId = preferencesManager.getUnitExtraDataManager()
//                        .getActiveStudyList(currentUser);
//                if (activeListId != -1)
//                    buttonFlags = OBMainViewController.SHOW_TOP_LEFT_BUTTON;
//                else
//                    buttonFlags = 0;
//                new ListMenu().open(buttonFlags, null);
//            }
//        } else if (ConfigManager.getInstance().getUserManagementPassword().equals(password)) {
//            if (!(currentSection instanceof IDisallowHourMenu))
//                UserMenu.getInstance().open(0, null);
//        } else if (ConfigManager.getInstance().getExitNightModePassword().equals(password)) {
//            if (disallowHourObservable != null) {
//                disallowHourObservable.dispose();
//                if (currentSection instanceof IDisallowHourMenu) {
//                    cleanUpAllSections();
//                    showProperMenu();
//                }
//                Toast.makeText(MainActivity.mainActivity,
//                        "محدودیت زمانی تا اجرای بعدی غیرفعال شد.",
//                        Toast.LENGTH_SHORT).show();
//            }
//        } else if (ConfigManager.getInstance().getBackupDatabasePassword().equals(password)) {
////            WorkRequest backupWorkRequest = OneTimeWorkRequest.from(BackupDatabaseWorker.class);
////            WorkManager.getInstance(MainActivity.mainActivity).enqueue(backupWorkRequest)
////                    .getState().observe(MainActivity.mainActivity, state -> {
////                if (state instanceof Operation.State.SUCCESS) {
////                    Toast.makeText(MainActivity.mainActivity,
////                            "بک‌آپ انجام شد.", Toast.LENGTH_LONG).show();
////                } else if (state instanceof Operation.State.FAILURE) {
////                    Toast.makeText(MainActivity.mainActivity,
////                            "بک‌آپ انجام نشد!", Toast.LENGTH_LONG).show();
////                }
////            });
//        } else if (ConfigManager.getInstance().getRestoreDatabasePassword().equals(password)) {
////            File backupDirectory = new File(MainActivity.mainActivity.getExternalFilesDir(null),
////                    "backup");
////            File[] backupFiles = backupDirectory.listFiles();
////            if (backupFiles != null) {
////                Arrays.sort(backupFiles, LastModifiedFileComparator.LASTMODIFIED_REVERSE);
////
////                boolean result = DatabaseRestore.restore(database,
////                        MainActivity.mainActivity.getDatabasePath("danak_db"), backupFiles[0]);
////                if (result) {
////                    OBSystemsManager.sharedManager.restartApp();
////                } else {
////                    Toast.makeText(MainActivity.mainActivity,
////                            "ری‌استور انجام نشد.",
////                            Toast.LENGTH_LONG).show();
////                }
////            } else {
////                Toast.makeText(MainActivity.mainActivity,
////                        "فایل بک‌آپ یافت نشد.",
////                        Toast.LENGTH_LONG).show();
////            }
//        }
//    }
//
//    //////////////////// UNIT /////////////////////////////////
//
//    public void unitCompleted(OBSectionController sectionController) {
//        OBMainViewController.getInstance().setButtonFlags(sectionController.buttonFlags());
//
//        // choose star color
//        int starColor;
//        if (currentUnits.contains(currentUnit)) {
//            starColor = starColors.get(currentUnits.indexOf(currentUnit));
//        } else {
//            starColor = OBUtils.getInstance().colorFromRGBString(
//                    ConfigManager.getInstance().getDefaultStarColor());
//        }
//
//        // show big star animation in unit
//        try {
//            sectionController.displayAward2(starColor);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        // close unit
//        if (!sectionController._aborting)
//            sectionController.exitEvent();
//
//        long currentUserId = preferencesManager.getUnitExtraDataManager().getCurrentUser();
//        long activeList = preferencesManager.getUnitExtraDataManager().getActiveStudyList(currentUserId);
//        boolean isWorkDayCompleted = preferencesManager.getUnitExtraDataManager()
//                .isWorkDayCompleted(currentUserId, activeList);
//
//        // show star in menus
//        if (currentUnits.contains(currentUnit)) {
//            if (isWorkDayCompleted) {
//                if (gridMenu != null) {
//                    int unitIndex = currentUnits.indexOf(currentUnit);
//                    preferencesManager.getUnitExtraDataManager()
//                            .addCompletedGridMenuUnitIndex(unitIndex, currentUserId, activeList);
//
//                    gridMenu.animateStarToSmallIcon(unitIndex, starColor);
//                }
//            } else {
//                if (studyMenu != null) {
//                    long lastStep = Math.max(doOnIoThread(() -> database.userActivityDAO()
//                            .getLastUserActivityStepInList(currentUserId, activeList)), 0);
//                    long unitListId = doOnIoThread(() -> database.unitListDAO()
//                            .getUnitList(activeList, lastStep + 1).getId());
//
//                    doOnIoThread(() -> database.userActivityDAO().setUserActivity(
//                            new UserActivityEntity(currentUserId, unitListId,
//                                    System.currentTimeMillis(), false)));
//
//                    studyMenu.animateStarToPosition(currentUnits.indexOf(currentUnit), starColor);
//
//                    updateListStatusLabel();
//                }
//            }
//        }
//
//        // if it's night time just show the proper menu
//        boolean isTimeInNightHours = DayHelper.isCurrentTimeBetweenDisallowHours(
//                nightModeStartHour, nightModeEndHour);
//        if (isTimeInNightHours && !disallowHourObservable.isDisposed()) {
//            cleanUpAllSections();
//            new DisallowHourMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//            return;
//        }
//
//        // move on
//        if (currentUnits.contains(currentUnit)) {
//            if (isWorkDayCompleted) {
//                gridMenu.makeMenuClickable();
//            } else {
//                goToNextStudyUnit();
//            }
//        }
//    }
//
//    private void startUnit(final UnitEntity unit, boolean hideBackButton) {
//        final String lastAppCode = ConfigManager.getInstance().getCurrentActivityFolder();
//        new OBRunnableSyncUI() {
//            @Override
//            public void ex() {
//                String lang = ConfigManager.getInstance().getCurrentLanguage();
//
//                try {
//                    ConfigManager.getInstance().updateConfigPaths(
//                            unit.getConfig(), false, "fa");
//                    if (hideBackButton) {
//                        OBMainViewController.getInstance()
//                                .setButtonFlags(OBMainViewController.SHOW_TOP_RIGHT_BUTTON);
//                    }
//                    if (OBMainViewController.getInstance().pushViewControllerWithNameConfig(
//                            unit.getTarget(), unit.getConfig(),
//                            true, true, unit.getParams())) {
//                        OBSystemsManager.sharedManager.setCurrentUnit(unit.getId());
//                        // todo
////                        startUnitInstanceTimeout(currentUnitInstance);
////                        openingCallback.run(currentUnitInstance, true);
//                    } else {
//                        Toast.makeText(MainActivity.mainActivity, unit.getTarget()
//                                + " hasn't been converted to Android yet.", Toast.LENGTH_LONG).show();
//
//                        ConfigManager.getInstance().updateConfigPaths(lastAppCode, false, lang);
//
//                        // todo
////                        openingCallback.run(currentUnitInstance, false);
////                        signalUnitSucceeded();
////                        closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);
//                    }
//                } catch (Exception ex) {
//                    Toast.makeText(MainActivity.mainActivity, unit.getTarget()
//                            + " failed to open.", Toast.LENGTH_LONG).show();
//
//                    Logger logger = Logger.getAnonymousLogger();
//                    logger.log(Level.SEVERE, "Error in runOnMainThread", ex);
//
//                    StringWriter sw = new StringWriter();
//                    PrintWriter pw = new PrintWriter(sw);
//                    ex.printStackTrace(pw);
//
//                    ConfigManager.getInstance().updateConfigPaths(lastAppCode, false, lang);
//
//                    // todo
////                    openingCallback.run(currentUnitInstance, false);
////                    signalUnitSucceeded();
////                    closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);
//                }
//            }
//        }.run();
//    }
//
//    private void goToNextStudyUnit() {
//        if (studyMenu == null)
//            return;
//
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
//                .getCurrentStudyUnitIndex(currentUserId, activeListId);
//        currentStudyUnitIndex += 1;
//        preferencesManager.getUnitExtraDataManager()
//                .setCurrentStudyUnitIndex(currentUserId, activeListId, currentStudyUnitIndex);
//
//        showStudyUnit();
//    }
//
//    private void showStudyUnit() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
//                .getCurrentStudyUnitIndex(currentUserId, activeListId);
//
//        // if current session's units are all completed, then close the study menu
//        if (currentStudyUnitIndex > currentUnits.size()) {
//            studyMenu.close(() -> onStudyMenuClosed(false));
//
//            preferencesManager.getUnitExtraDataManager()
//                    .setWorkDayCompleted(currentUserId, activeListId, true);
//            return;
//        }
//
//        studyMenu.setBottomRightLabel(currentStudyUnitIndex + " از " + currentUnits.size());
//
//        currentUnit = currentUnits.get(currentStudyUnitIndex - 1);
//        String unitIcon = getStudyUnitIconPath(currentUnit.getIcon());
//
//        int completedUnitsCount = doOnIoThread(() -> database.userActivityDAO()
//                .getLastUserActivityStepInList(currentUserId, activeListId)).intValue();
//        if (completedUnitsCount >= sessionUnitCount * 4 && currentStudyUnitIndex == 1) {
//            studyMenu.sayGreetingAndDay(unitIcon);
//        } else if (completedUnitsCount >= sessionUnitCount * 4 && currentStudyUnitIndex > 1) {
//            studyMenu.animateBigIcon(unitIcon, true);
//            studyMenu.sayTouchTheBigButton();
//        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 1) {
//            studyMenu.sayIntroduction(unitIcon);
//        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 2) {
//            studyMenu.sayNowTouchThisBigButton(unitIcon);
//        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 3) {
//            studyMenu.animateBigIcon(unitIcon, true);
//            studyMenu.sayLetsSeeWhatsNext();
//        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex == 4) {
//            studyMenu.animateBigIcon(unitIcon, true);
//            studyMenu.sayYouKnowWhatToDo();
//        } else if (completedUnitsCount < sessionUnitCount * 4 && currentStudyUnitIndex > 4) {
//            studyMenu.animateBigIcon(unitIcon, true);
//            studyMenu.sayTouchTheBigButton();
//        }
//    }
//
//    private void chooseUnits() {
//        sessionUnitCount = getSessionUnitCount();
//
//        chooseStarColors();
//
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
//                .getCurrentStudyUnitIndex(currentUserId, activeListId);
//        int lastCompletedUnitStep = doOnIoThread(() ->
//                database.userActivityDAO()
//                        .getLastUserActivityStepInList(currentUserId, activeListId)).intValue();
//
//        if (DayHelper.getCurrentDay() > preferencesManager
//                .getUnitExtraDataManager().getLastWorkDay(currentUserId, activeListId)) {
//            Map<Long, ListStatusEntity> studyLists = unitManager.getStudyListsWithProgress(currentUserId);
//            if (studyLists.get(activeListId) == COMPLETED) {
//                preferencesManager.getUnitExtraDataManager().setActiveStudyList(currentUserId, -1);
//                new ListMenu().open(0, null);
//                return;
//            }
//
//            currentUnits = doOnIoThread(() -> database.unitListDAO()
//                    .getStudyUnits(activeListId, lastCompletedUnitStep + 1, sessionUnitCount));
//
//            preferencesManager.getUnitExtraDataManager()
//                    .resetCompletedGridMenuUnitIndexes(currentUserId,activeListId);
//            preferencesManager.getUnitExtraDataManager()
//                    .setCurrentStudyUnitIndex(currentUserId, activeListId, 1);
//            preferencesManager.getUnitExtraDataManager()
//                    .setWorkDayCompleted(currentUserId, activeListId, false);
//            preferencesManager.getUnitExtraDataManager()
//                    .setLastWorkDay(currentUserId, activeListId, DayHelper.getCurrentDay());
//        } else {
//            int startStep = Math.max(lastCompletedUnitStep - (currentStudyUnitIndex - 2), 1);
//            currentUnits = doOnIoThread(() -> database.unitListDAO()
//                    .getStudyUnits(activeListId, startStep, sessionUnitCount));
//        }
//
//        showProperMenu();
//    }
//
//    private void chooseUnitsForExplorerMode(int pageNumber) {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//
//        currentUnits = doOnIoThread(() -> database.unitListDAO()
//                .getStudyUnits(activeListId, (pageNumber - 1) * sessionUnitCount + 1, sessionUnitCount));
//    }
//
//    private void showProperMenu() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//
//        if (currentUserId == -1) {
//            currentUserId = doOnIoThread(() ->
//                    database.userDAO().createUser(new UserEntity("کاربر", "پیش‌فرض")));
//            preferencesManager.getUnitExtraDataManager().setCurrentUser(currentUserId);
//        }
//        if (activeListId == -1) {
//            new ListMenu().open(0, null);
//            return;
//        }
//
//        boolean isTimeInNightHours = DayHelper.isCurrentTimeBetweenDisallowHours(
//                nightModeStartHour, nightModeEndHour);
//        if (isTimeInNightHours
//                && !disallowHourObservable.isDisposed() && currentSection instanceof IMenu) {
//            return;
//        }
//
//        if (preferencesManager.getUnitExtraDataManager()
//                .isWorkDayCompleted(currentUserId, activeListId)) {
//            gridOpenedByRemus = true;
//            new GridMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//        } else {
//            new SplashScreenMenu().open(0,
//                    "presenterName=" + getPresenterNameOfActiveList());
//        }
//
//    }
//
//    /**
//     * Choose star colors for current session's units.
//     */
//    private void chooseStarColors() {
//        Collections.shuffle(ConfigManager.getInstance().getStarColors());
//        for (String s : ConfigManager.getInstance().getStarColors()
//                .subList(0, sessionUnitCount)) {
//            starColors.add(OBUtils.getInstance().colorFromRGBString(s));
//        }
//    }
//
//    private List<Integer> getCorrectStarColors() {
//        long currentUserId = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeListId = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUserId);
//        int currentStudyUnitIndex = preferencesManager.getUnitExtraDataManager()
//                .getCurrentStudyUnitIndex(currentUserId, activeListId);
//        int lastCompletedStep = doOnIoThread(() -> database.userActivityDAO()
//                .getLastUserActivityStepInList(currentUserId, activeListId)).intValue();
//
//        List<Integer> correctStarColors = new ArrayList<>();
//        int startStep = Math.max(lastCompletedStep - (currentStudyUnitIndex - 2), 1);
//        List<Boolean> unitsSkipped = doOnIoThread(() -> database.userActivityDAO()
//                .isUnitsSkipped(currentUserId, activeListId, startStep, lastCompletedStep));
//        for (int i = 0; i < unitsSkipped.size(); i++) {
//            if (unitsSkipped.get(i)) {
//                correctStarColors.add(null);
//                continue;
//            }
//            correctStarColors.add(starColors.get(i));
//        }
//
//        return correctStarColors;
//    }
//
//    private String getStudyUnitIconPath(String icon) {
//        return "masterlists/community_fa/icons/" + icon + ".png";
//    }
//
//    private String getStudyUnitSmallIconPath(String icon) {
//        return "masterlists/community_fa/icons/" + icon + "_small.png";
//    }
//
//    private String getPlayZoneUnitIconPath(String icon) {
//        return "masterlists/playzone_fa/icons/" + icon + ".png";
//    }
//
//    private String getLibraryUnitIconPath(String icon) {
//        return "masterlists/library_fa/icons/" + icon + "_small.png";
//    }
//
//    //////////////////// SECTIONS /////////////////////////////////
//
//    private void cleanUpAllSections() {
//        OBMainViewController.getInstance().cleanUpAll();
//        if (userMenu != null)
//            userMenu.close(this::onUserMenuClosed);
//    }
//
//    //////////////////// DATA /////////////////////////////////
//
//    /**
//     * Provide Presenter name of active list of current user.
//     *
//     * @return The Presenter name. This can be null.
//     */
//    private String getPresenterNameOfActiveList() {
//        long currentUser = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeList = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUser);
////        String presenterName = doOnIoThread(() ->
////                database.listDAO().getListPresenterNameById(activeList), true);
//        String presenterName = "";
//        return presenterName == null ? "" : presenterName;
//    }
//
//    /**
//     * Provide the unit count of current session depending on the active list for active user.
//     * @return The session unit count.
//     */
//    private int getSessionUnitCount() {
//        long currentUser = preferencesManager.getUnitExtraDataManager()
//                .getCurrentUser();
//        long activeList = preferencesManager.getUnitExtraDataManager()
//                .getActiveStudyList(currentUser);
//        return doOnIoThread(() -> database.listDAO().getListSessionUnitCountById(activeList));
//    }
//}
