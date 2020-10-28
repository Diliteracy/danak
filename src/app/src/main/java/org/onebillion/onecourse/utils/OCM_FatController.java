// ORIGINAL TIMING

package org.onebillion.onecourse.utils;

import android.app.AlarmManager;
import android.content.Intent;
import android.graphics.PointF;
import android.os.Handler;
import android.util.ArrayMap;
import android.widget.Toast;

import org.onebillion.onecourse.R;
import org.onebillion.onecourse.controls.OBControl;
import org.onebillion.onecourse.controls.OBGroup;
import org.onebillion.onecourse.mainui.MainActivity;
import org.onebillion.onecourse.mainui.OBMainViewController;
import org.onebillion.onecourse.mainui.OBSectionController;
import org.onebillion.onecourse.mainui.OC_SectionController;
import org.onebillion.onecourse.mainui.oc_playzone.OC_PlayZoneAsset;
import org.onebillion.onecourse.savadd.KCIS_FatController;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.onebillion.onecourse.mainui.OBViewController.MainViewController;

/**
 * Created by michal on 02/08/2017.
 * Fat Controller is the main source of logic of the software. It contains current user, session,
 * setups up units, menus etc. It's a single point decision that tells system what screen to display.
 */

public class OCM_FatController extends OBFatController implements OBSystemsManager.TimeSynchronizationReceiver
{
    public final static int STUDY_LISTID=1,
            PLAYZONE_LISTID=2,
            LIBRARY_LISTID=3;

    public int scoreCorrect,scoreWrong;
    public float finalScore;
    public Map<String,Integer> colourDict;
    public long sessionSegmentLastActive;
    public OCM_FatReceiver menu;

    private float lockBatteryLevel;
    private int unitAttemptsCount, disallowStartHour, disallowEndHour, playzoneActiveHour, playzoneLockTimeout, studyListLoopWeek;
    private OCM_MlUnitInstance currentUnitInstance;
    private OCM_User currentUser;
    private int currentSessionId, currentSessionDay;
    private int currentStudyListMaxWeek = 1, currentPlayzoneListMaxDay = 1;
    private long currentSessionStartTime, currentSessionEndTime, currentSessionWorkTime;
    private boolean allowsTimeOuts, showUserName;
    private Date startDate;
    private List<OCM_MlUnitInstance> unitInstancesList;

    private int replayAudioCount;
    private String menuAppCode;

    private Handler timeoutHandler;
    private Runnable timeoutRunnable;

    private boolean testMenuMode;

    public static final int SESSION_VALID_COUNT = 10,
            COLOUR_COUNT = 20,
            MAX_PZ_ASSETS = 30;

    public static final int OFC_UNIT_SUCCEEDED = 1,
            OFC_UNIT_FAILED = 2,
            OFC_UNIT_TIMED_OUT = 3,
            OFC_SESSION_NEW = 4,
            OFC_SESSION_LOCKED = 5,
            OFC_BATTERY_LOW = 6,
            KCIS_UPDATE_GRID = 7,
            KCIS_UPDATE_STARS = 8;

    private static final int ALARM_DAY_LOCK = 1,
            ALARM_DAY_UNLOCK = 2,
            ALARM_PLAYZONE_UNLOCK = 3;

    public void goToNextDay() {
        KCIS_FatController.onNextGridButtonClicked(menu);
    }

    public void goToPreviousDay() {
        KCIS_FatController.onPreviousGridButtonClicked(menu);
    }

    public void userActivityOccurred(long systime)
    {
        sessionSegmentLastActive = systime;
    }

    @Override
    public int databaseResource()
    {
        return R.raw.ocm_tables;
    }

    @Override
    public int buttonFlags()
    {
        int result = OBMainViewController.SHOW_TOP_RIGHT_BUTTON | OBMainViewController.SHOW_BOTTOM_LEFT_BUTTON | OBMainViewController.SHOW_BOTTOM_RIGHT_BUTTON;

        if (showBackButton())
            result = result | OBMainViewController.SHOW_TOP_LEFT_BUTTON;
        return result;
    }

    private boolean showBackButton()
    {
        if(currentUnitInstance != null && currentUnitInstance.mlUnit.showBack == 1)
            return true;

        return currentUnitInstance == null || OBConfigManager.sharedManager.shouldShowBackArrow();
    }

    public interface SectionOpeningCallback
    {
        public void run (OCM_MlUnitInstance unitInstance, boolean success);
    }

    /* Date/Time functions
     */

    @Override
    public void timeReceived(long timestamp)
    {
        MainActivity.log("OCM_FatController.timeReceived "+timestamp);
        if(startDate != null)
        {
            if(getDaysBetweenTimestamps(startDate.getTime(), timestamp) >= 0)
            {
                OBSystemsManager.sharedManager.setSystemTime(timestamp);
                prepareAlarm();
            }
        }
        else
        {
            OBSystemsManager.sharedManager.setSystemTime(timestamp);
        }

    }

    /**
     * Checks if current system clock provides correct time.
     * Time is considered incorrect if it's year is lower than 2017
     * or when current day is before the trial start date.
     *
     * @return true if time is incorrect.
     */
    public boolean currentTimeIsDirty()
    {
        return timestampIsDirty(System.currentTimeMillis());
    }

    public boolean timestampIsDirty(long timestampMillis)
    {
        if(startDate == null)
        {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(timestampMillis);
            return calendar.get(Calendar.YEAR) < 2017;
        }
        else
        {
            return getDaysBetweenTimestamps(startDate.getTime(), timestampMillis) < 0;
        }
    }


    /**
     * @return current timestamp in seconds.
     */
    public long getCurrentTime()
    {
        return  System.currentTimeMillis()/1000;
    }

    public int getCurrentDay()
    {
        return KCIS_FatController.getCurrentDay();
    }

    /**
     * Get amount of days since the first day of usage(Start Day). This is the base for calculations
     * of current weeks and masterlist weeks below.
     * @return days since Start Day starting from 1(1 is Start Day)
     */
    public int getDaysSinceStartDate()
    {
        if(startDate == null)
            return 1;

        int currentDay = getDaysSinceTimestamp(startDate.getTime());
        if (currentDay > 0)
            return currentDay + 1;
        else
            return 1;
    }

    private int getDaysSinceTimestamp(long timestamp)
    {
        return getDaysBetweenTimestamps(timestamp,getCurrentTime()*1000);
    }

    private int getDaysBetweenTimestamps(long millisFrom, long millisTo)
    {
        long dayLengthMillisec = 1000 * 60 * 60 * 24;
        int dayDif = (int)Math.floor((millisTo - millisFrom) / dayLengthMillisec);
        return dayDif;
    }

    /**
     * Current week since Start Day.
     * @return int starting from 1(first week of usage)
     */
    public int getCurrentWeek()
    {
        return KCIS_FatController.getCurrentWeek();
    }

    /**
     * Gets current day of the week for the child menu.
     * @return int 1-7 where 1 - Monday
     */
    public int getCurrentDayOfWeek()
    {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        day--;
        if(day<1)
            day = 7;
        return day;
    }

    /**
     * Get day for study masterlist.
     * This day loops up back to studyListLoopWeek once the date is beyond the lenght of masterlist
     * @return int day number since start date
     */
    public int getMasterlistDay()
    {
        int lastDay = currentStudyListMaxWeek * 7;
        int currentDay = getCurrentDay();
        if(currentDay <= lastDay)
        {
            return currentDay;
        }
        else
        {
            int currentRestartWeek = studyListLoopWeek;
            if(currentRestartWeek > currentStudyListMaxWeek)
                currentRestartWeek = 1;
            int restartDay = (currentRestartWeek-1)*7 + 1;
            return restartDay + ((currentDay - lastDay - 1) % (lastDay - restartDay + 1));
        }
    }

    /**
     *   Get day for playzone masterlist.
     *   Playzone days loop up just like study masterlist days do.
     * @return int day number since start date
     */
    public int getPlayzoneDay()
    {
        int currentDay = getMasterlistDay();
        return ((currentDay-1)%currentPlayzoneListMaxDay)+1;
    }

    public int getMaxStudyWeek()
    {
        return currentStudyListMaxWeek < 68 ? 68 : currentStudyListMaxWeek;
    }

    public int getMasterlistWeek()
    {
        return (int)Math.ceil(getMasterlistDay() / 7.0f);
    }

    private void prepareAlarm()
    {
        if(disallowEndHour == disallowStartHour)
            return;

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(getCurrentTime() * 1000);
        //calendar.add(Calendar.DATE,1);

        //day lock
        calendar.set(Calendar.HOUR_OF_DAY, disallowStartHour);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        OBAlarmManager.scheduleRepeatingAlarm(calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, ALARM_DAY_LOCK);

        //day unlock
        calendar.set(Calendar.HOUR_OF_DAY, disallowEndHour);
        OBAlarmManager.scheduleRepeatingAlarm(calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, ALARM_DAY_UNLOCK);

        //play zone active
        calendar.set(Calendar.HOUR_OF_DAY, playzoneActiveHour);
        OBAlarmManager.scheduleRepeatingAlarm(calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, ALARM_PLAYZONE_UNLOCK);
    }

    public void checkCurrentStatus()
    {
        if(testMenuMode)
            return;

        boolean batteryStatusLow = batteryStatusLow();
        if(batteryStatusLow ||
                currentSessionLocked() ||
                checkAndPrepareNewSession())
        {
//            closeCurrentUnitInstance(batteryStatusLow ? OCM_MlUnitInstance.STATUS_BATTERY_LOW
//                    : OCM_MlUnitInstance.STATUS_SESSION_LOCKED,MainViewController().topController());

            if(currentSessionLocked())
                signalSessionLocked();
            else if(batteryStatusLow())
                signalBatteryLow();
            else if(currentSessionReadyToStart())
                signalNewSession();

            quitToTopMenu();
        }
    }

    /*
    UnitInstance timeout
     */

    /**
     * Starts timer (as handler) for unit instances timeout
     * @param unitInstance
     */
    public void startUnitInstanceTimeout(final OCM_MlUnitInstance unitInstance)
    {
        cancelTimeout();

        if(unitInstance.mlUnit.targetDuration <= 0)
            return;

        timeoutRunnable = new Runnable()
        {
            @Override
            public void run()
            {
                if(checkTimeout(unitInstance))
                    timeoutHandler.postDelayed(this,60*1000);
            }
        };

        timeoutHandler.postDelayed(timeoutRunnable,(int)(unitInstance.mlUnit.targetDuration)*1000);
    }

    public void cancelTimeout()
    {
        if(timeoutRunnable != null)
            timeoutHandler.removeCallbacks(timeoutRunnable);

        timeoutRunnable = null;
    }

    /**
     * Checks if timeout for unit instance should be allowed
     * @param unitInstance
     * @return
     */
    public boolean checkTimeout(OCM_MlUnitInstance unitInstance)
    {
        if (!KCIS_FatController.allowsTimeOuts)
            return false;

        if(unitInstance == null)
            return false;

        if(unitInstance.mlUnit.targetDuration < 0)
            return false;

        if(unitInstance != currentUnitInstance)
            return false;

        if(unitInstance.sectionController == null || unitInstance.sectionController._aborting)
            return false;

        if((unitInstance.startTime + unitInstance.mlUnit.targetDuration) <= getCurrentTime())
        {
            timeOutUnit(unitInstance);
            return false;
        }
        return true;
    }

    /**
     * triggers timeouts for the unit instance if possible
     * @param unitInstance
     */
    public void timeOutUnit(OCM_MlUnitInstance unitInstance)
    {
        if(currentSessionLocked())
        {
            signalSessionLocked();
        }
        else
        {
            boolean skipUnit = ((unitInstance.typeid == OCM_MlUnitInstance.INSTANCE_TYPE_STUDY ||
                    unitInstance.typeid == OCM_MlUnitInstance.INSTANCE_TYPE_EXTRA) &&
                    unitInstance.seqNo >= KCIS_FatController.maxUnitAttemptsCount - 1);

//                if(skipUnit && unitInstance.mlUnit.starOrder > 0)
//                    unitInstance.starColour = nextStarColourFromDB(db,unitInstance.typeid);

            setUnitInstanceStatus(unitInstance, OCM_MlUnitInstance.STATUS_UNIT_TIMEOUT);
//                unitInstance.updateDataInDB(db);

            if(skipUnit)
                signalUnitFailed();
            else
                signalUnitTimedOut();
        }
        unitInstancesList.remove(unitInstance);
        currentUnitInstance = null;
        if(unitInstance.sectionController != null && !unitInstance.sectionController._aborting)
            unitInstance.sectionController.exitEvent();
        unitInstance.sectionController = null;
    }


    /**
     * Sets all the fields for unit instance such us score, end time, elapsed time
     * @param unitInstance
     * @param statusid of unit completion. Aside from standard completion, the unit instance
     *                 might be closed because of timeout, low battery status, night time etc
     *                 (Full list of statuses on top of OCM_MlUnitInstance file)
     */
    private void setUnitInstanceStatus(OCM_MlUnitInstance unitInstance, int statusid)
    {
        unitInstance.statusid = statusid;
        unitInstance.endTime = getCurrentTime();
        unitInstance.scoreCorrect = scoreCorrect;
        unitInstance.scoreWrong = scoreWrong;
        unitInstance.elapsedTime = (int)(unitInstance.endTime - unitInstance.startTime);
        unitInstance.addExtraData("replay_audio",replayAudioCount);
        if(unitInstance.mlUnit.targetDuration > 0 &&
                unitInstance.elapsedTime > unitInstance.mlUnit.targetDuration)
            unitInstance.elapsedTime = unitInstance.mlUnit.targetDuration;
    }

    /*
    callbacks
     */
    @Override
    public void onAlamReceived(Intent intent, OBSectionController cont)
    {
        checkCurrentStatus();
    }

    @Override
    public void onPause(OBSectionController cont)
    {

    }
    @Override
    public void onResume(OBSectionController cont)
    {
        checkCurrentStatus();
        checkTimeout(currentUnitInstance);
    }

    @Override
    public void onExitSection(OBSectionController cont)
    {
        // mohammad
        if (currentUnitInstance != null &&
                currentUnitInstance.typeid == OCM_MlUnitInstance.INSTANCE_TYPE_COMMUNITY) {
            KCIS_FatController.setNextGridButtonVisibility(true);
            KCIS_FatController.setPreviousGridButtonVisibility(true);
        }
        // end
        cancelTimeout();
//        closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_USER_CLOSED, cont);
    }

    @Override
    public void onReplayAudioButtonPressed()
    {
        if (currentUnitInstance != null)
        {
            replayAudioCount++;
        }
    }

    @Override
    public void onSectionStarted(OBSectionController controller)
    {
        if (currentUnitInstance != null)
        {
            currentUnitInstance.sectionController = controller;
        }
    }

    /* Database functions
     */

    @Override
    public void startUp()
    {
        // initial setup
        //DBSQL.deleteDB();
        unitInstancesList = new ArrayList<>();
        try
        {
            String disallowHours = OBConfigManager.sharedManager.getFatControllerNightModeHours();
            String[] disallowArray = disallowHours.split(",");
            disallowStartHour = Integer.valueOf(disallowArray[0]);
            disallowEndHour = Integer.valueOf(disallowArray[1]);
            showUserName = OBConfigManager.sharedManager.shouldFatControllerShowUserName();
            playzoneActiveHour = OBConfigManager.sharedManager.getFatControllerPlayzoneActiveHour();
            lockBatteryLevel = OBConfigManager.sharedManager.getBatteryMaxValueForLevel(OBConfigManager.BATTERY_LEVEL_CRITICAL);
            playzoneLockTimeout = OBConfigManager.sharedManager.getFatControllerPlayzoneLockTimeout();
            studyListLoopWeek = OBConfigManager.sharedManager.getFatControllerStudyLoopWeek();
            if (studyListLoopWeek < 0) studyListLoopWeek = 1;
            if (lockBatteryLevel < 0) lockBatteryLevel = 10;
        }
        catch (Exception e)
        {
            KCIS_FatController.maxUnitAttemptsCount = 1;
            disallowStartHour = 22;
            disallowEndHour = 5;
            showUserName = false;
            KCIS_FatController.allowsTimeOuts = false;
            playzoneActiveHour = 12;
            lockBatteryLevel = 10;
            playzoneLockTimeout = 10;
            studyListLoopWeek = 1;
        }
        //
        timeoutHandler = new Handler();
        // Setup screen
        Boolean usesSetupMenu = OBConfigManager.sharedManager.isSetupMenuEnabled();
        Boolean isSetupComplete = OBPreferenceManager.getBooleanPreference(OBPreferenceManager.PREFERENCES_SETUP_COMPLETE);
        long trialTimestamp = OBPreferenceManager.getLongPreference(OBPreferenceManager.PREFERENCES_TRIAL_START_TIMESTAMP);
        if(trialTimestamp < 0 && currentTimeIsDirty())
            isSetupComplete = false;
        //
        if (usesSetupMenu && !isSetupComplete)
        {
            // before overriding the app_code save it in the preferences to restore after setup is complete
            testMenuMode = true;
            menuAppCode = OBConfigManager.sharedManager.getCurrentActivityFolder();
            OBConfigManager.sharedManager.updateConfigPaths(OBConfigManager.sharedManager.getSetupMenuFolder(), true);
            //
            String setupClassName = OBConfigManager.sharedManager.getSetupMenuClassName();
            if (setupClassName != null)
            {
                MainActivity.mainViewController.pushViewControllerWithName(setupClassName, false, true, "menu");
            }
        }
        else
        {
            testMenuMode = false;
            // setup is now complete: continue as usual
            prepareAlarm();
            //
            resetTempData();
            // restore app_code is it's coming from setup
            if (menuAppCode != null)
            {
                OBConfigManager.sharedManager.updateConfigPaths(menuAppCode, true);
            }
            //
            String menuClassName = OBConfigManager.sharedManager.getMenuClassName();
            String appCode = OBConfigManager.sharedManager.getCurrentActivityFolder();
            //
            MainActivity.log("OC_FatController:startUp: pushing view controller [%s] [%s]", menuClassName, appCode);
            //
            if (menuClassName != null && appCode != null)
            {
                OBBrightnessManager.sharedManager.onContinue();


                if (!MainViewController().pushViewControllerWithNameConfig(menuClassName, appCode, false, true, null, true))
                {
                    MainActivity.log("OC_FatController:startUp:unable to load view controller [%s] [%s]", menuClassName, appCode);
                }
            }
        }
    }

    private void quitToTopMenu()
    {
        List<OBSectionController> controllers = MainViewController().viewControllers;
        for(int i = (int)controllers.size() -1; i>=1; i--)
        {
            quitEvent(controllers.get(i));
        }
        if(currentUnitInstance != null)
        {
            currentUnitInstance.sectionController = null;
        }
        MainViewController().popViewControllerToBottom(true);
    }

    private void quitEvent(OBSectionController sectionController)
    {
        if (!sectionController._aborting)
        {
            sectionController.cleanUp();
        }
    }

    /*
    Section functions
    */

    public void initScores()
    {
        if(currentUnitInstance == null)
            return;
        scoreCorrect = scoreWrong = replayAudioCount = 0;
    }

    @Override
    public void gotAnswerRight(int amount)
    {
        scoreCorrect += amount;
    }

    @Override
    public void gotAnswerWrong(int amount)
    {
        scoreWrong += amount;
    }

    @Override
    public void completeEvent(OBSectionController cont)
    {
        completeEventWithStar(cont, true);
    }


    public void completeEventWithStar(OBSectionController cont, boolean stars)
    {
        OBSystemsManager.sharedManager.setCurrentUnit(null);
        cancelTimeout();
        int starColour = -1;
        if(currentUnitInstance != null)
        {
            updateScores();
            if (currentSessionLocked())
                signalSessionLocked();
            else
                signalUnitSucceeded();

            starColour = currentUnitInstance.starColour;
        }
        if(stars)
        {
            try {
                if (cont instanceof OC_SectionController && starColour > 0)
                    ((OC_SectionController) cont).displayAward2(colourDict.get(String.format("star_%d", starColour)));
                else
                    cont.displayAward();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(!cont._aborting)
            cont.exitEvent();

        // mohammad
        if (currentUnitInstance != null &&
                currentUnitInstance.typeid == OCM_MlUnitInstance.INSTANCE_TYPE_COMMUNITY) {
            KCIS_FatController.setNextGridButtonVisibility(true);
            KCIS_FatController.setPreviousGridButtonVisibility(true);
            unitInstancesList.remove(currentUnitInstance);
            currentUnitInstance.sectionController = null;
            currentUnitInstance = null;
        }
        // end
    }

    public void triggerTimeoutUnit()
    {
        timeOutUnit(currentUnitInstance);
    }

    @Override
    public void updateScores() // TODO: this needs new body
    {
//        DBSQL db = null;
//        try
//        {
//            db = new DBSQL(true);
//            int tot = scoreCorrect + scoreWrong;
//            finalScore = 1;
//            if (tot > 0)
//                finalScore = scoreCorrect * 1.0f / tot;
//
//            setUnitInstanceStatus(currentUnitInstance,OCM_MlUnitInstance.STATUS_COMPLETED);
//            if(currentUnitInstance.mlUnit.masterlistid == currentUser.studylistid
//                    && currentUnitInstance.mlUnit.typeid != OCM_MlUnit.TYPE_DIAGNOSTIC)
//                currentUnitInstance.starColour = nextStarColourFromDB(db, currentUnitInstance.typeid);
//
//            currentUnitInstance.updateDataInDB(db);
//        }
//        catch(Exception e)
//        {
//            MainActivity.log("OCM_FatController: database access error: " + e.getMessage());
//        }
//        finally
//        {
//            if(db != null)
//                db.close();
//        }
    }

    /*
    Menu signals
     */

    public static Map<String,Object> commandWith(int code, OCM_MlUnitInstance unitInstance)
    {
        Map<String,Object> command = new ArrayMap<>();
        command.put("code", code);
        if(unitInstance != null)
            command.put("instance", unitInstance);
        return command;
    }

    public void signalUnitFailed()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_UNIT_FAILED,currentUnitInstance));
    }

    public void signalUnitSucceeded()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_UNIT_SUCCEEDED,currentUnitInstance));
    }

    public void signalUnitTimedOut()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_UNIT_TIMED_OUT,null));
    }

    public void signalNewSession()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_SESSION_NEW,null));
    }

    public void signalSessionLocked()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_SESSION_LOCKED,null));
    }

    public void signalBatteryLow()
    {
        if(menu != null)
            menu.receiveCommand(commandWith(OFC_BATTERY_LOW,null));
    }

    /*
    Data for menu
     */

    /**
     * Information provided to the child menu to generate the current screen
     * @return Map containing information about next unit, community mode state
     */
    public Map<String,Object> getNextUnitData()
    {
        return KCIS_FatController.getNextUnitData();
    }

    public void jumpToCommunity()
    {
        Map<String,Object> dict = getNextUnitData();
        while(!(boolean)dict.get("community"))
        {
            OCM_MlUnit unit = (OCM_MlUnit)dict.get("unit");
            int typeId;
            if(unit.extraunitid > 0)
                typeId = OCM_MlUnitInstance.INSTANCE_TYPE_EXTRA;
            else
                typeId = OCM_MlUnitInstance.INSTANCE_TYPE_STUDY;
            sectionStartedWithUnit(unit,typeId);
            updateScores();
            currentUnitInstance = null;
            dict = getNextUnitData();
        }
    }

    /**
     *
     * @return list of units for community mode(after 15 study units have been completed)
     */
    public List<OCM_MlUnit> getUnitsForGrid()
    {
        return KCIS_FatController.getUnitsForGrid();
    }

    /**
     *
     * @return int 0-30
     * 0 - new moon(no moon visible)
     * 15 - full moon
     * 1-14, 16-30 part moon visible
     */
    public int getCurrentMoonPhase()
    {
        Calendar calendar = Calendar.getInstance();
        int lp = 2551443; // full moon phase(from full to full) in seconds
        calendar.setTimeInMillis(getCurrentTime()*1000);
        calendar.set(Calendar.HOUR_OF_DAY,20);
        calendar.set(Calendar.MINUTE,35);
        calendar.set(Calendar.SECOND,0);
        long now = calendar.getTimeInMillis();

        calendar.set(Calendar.YEAR,1970);
        calendar.set(Calendar.MONTH,Calendar.JANUARY);
        calendar.set(Calendar.DATE,7);
        long new_moon = calendar.getTimeInMillis();
        long phase = ((now - new_moon)/1000) % lp;
        return (int)(Math.floor(phase /(24*3600)) + 1);
    }

    public Map<String,Object> getCurrentCommand()
    {
        int code = -1;
        if(batteryStatusLow())
            code = OFC_BATTERY_LOW;
        else if(currentSessionLocked())
            code = OFC_SESSION_LOCKED;
        else if(currentSessionReadyToStart())
            code =  OFC_SESSION_NEW;
        else
            code = OFC_UNIT_SUCCEEDED;

        Map<String,Object> command = new ArrayMap<>();
        command.put("code", code);
        return command;
    }

    public boolean playZoneActive()
    {
        if(currentTimeIsDirty())
            return true;

        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTimeInMillis(getCurrentTime()*1000);
        int hourNow = currentCalendar.get(Calendar.HOUR_OF_DAY);

        return hourNow >= playzoneActiveHour;
    }

    public boolean communityModeActive()
    {
        return currentSessionStandardUnitCount() >= KCIS_FatController.getUnitCount();
    }

    /*
    Stars functions
     */

    public List<Integer> getStarsForSession()
    {
        List<Integer> coloursList = new ArrayList<>();
        return coloursList;
    }

    /**
     * Check and fix any missing starts in case of failure when it was not awarded(etc when battery low was triggered)
     * @param sessionId
     */
    public void fixMissingStars(int sessionId) // TODO: this needs new body
    {

    }


    /*
    Section start commands
     */

    public void sectionStartedWithUnit(OCM_MlUnit unit,int type)
    {
        currentUnitInstance =  OCM_MlUnitInstance.initWithMlUnit(unit,new OCM_User().userid ,currentSessionId,getCurrentTime(),getCurrentWeek(),type);
        initScores();
    }

    /**
     * Start section without any tracking for testing purposes(via xprize menu)
     * @param unit
     */
    public void startSectionByUnitNoUser(final OCM_MlUnit unit)
    {
        final String lastAppCode = OBConfigManager.sharedManager.getCurrentActivityFolder();
        currentUnitInstance = null;
        //
        new OBRunnableSyncUI()
        {
            @Override
            public void ex ()
            {
                String lang = OBConfigManager.sharedManager.getCurrentLanguage();
                //
                try
                {
                    OBConfigManager.sharedManager.updateConfigPaths(unit.config, false, unit.lang);
                    if(MainViewController().pushViewControllerWithNameConfig(unit.target,unit.config,true,true,unit.params))
                    {

                    }
                    else
                    {
                        if (OBConfigManager.sharedManager.isDebugEnabled())
                        {
                            Toast.makeText(MainActivity.mainActivity, unit.target + " hasn't been converted to Android yet.", Toast.LENGTH_LONG).show();
                            OBConfigManager.sharedManager.updateConfigPaths(lastAppCode, false, lang);
                        }
                    }
                }
                catch (Exception exception)
                {
                    if (OBConfigManager.sharedManager.isDebugEnabled())
                    {
                        Toast.makeText(MainActivity.mainActivity, unit.target + " failed to open the unit.", Toast.LENGTH_LONG).show();
                        OBConfigManager.sharedManager.updateConfigPaths(lastAppCode, false, lang);
                    }
                    Logger logger = Logger.getAnonymousLogger();
                    logger.log(Level.SEVERE, "Error in runOnMainThread", exception);

                    OBConfigManager.sharedManager.updateConfigPaths(lastAppCode, false, lang);
                }
            }
        }.run();
    }

    /**
     * Setup and start unit for current user.
     * @param unit
     * @param instanceType
     * @param openingCallback callback triggered after opening or failing to open the unit
     */
    public void startUnit(final OCM_MlUnit unit, final int instanceType, final SectionOpeningCallback openingCallback)
    {
        // mohammad
        KCIS_FatController.setNextGridButtonVisibility(false);
        KCIS_FatController.setPreviousGridButtonVisibility(false);
        // end
        sectionStartedWithUnit(unit, instanceType);
        final String lastAppCode = OBConfigManager.sharedManager.getCurrentActivityFolder();
        new OBRunnableSyncUI()
        {
            @Override
            public void ex ()
            {

                String lang = OBConfigManager.sharedManager.getCurrentLanguage();
                //
                try
                {

                    //TEST PARAMS
                    /*unit.config = "oc-community";
                    unit.target = "OCM_TestEvent";
                    unit.params = "test";*/

                    OBConfigManager.sharedManager.updateConfigPaths(unit.config, false, unit.lang);
                    if(MainViewController().pushViewControllerWithNameConfig(unit.target,unit.config,true,true,unit.params))
                    {
                        unitInstancesList.add(currentUnitInstance);
                        if (OBConfigManager.sharedManager.isDebugEnabled())
                        {
                            OBSystemsManager.sharedManager.setCurrentUnit(unit.key);
                        }
                        startUnitInstanceTimeout(currentUnitInstance);
                        openingCallback.run(currentUnitInstance, true);
                    }
                    else
                    {
                        if (OBConfigManager.sharedManager.isDebugEnabled())
                        {
                            Toast.makeText(MainActivity.mainActivity, unit.target + " hasn't been converted to Android yet.", Toast.LENGTH_LONG).show();
                        }
                        OBConfigManager.sharedManager.updateConfigPaths(lastAppCode, false, lang);

                        openingCallback.run(currentUnitInstance, false);
                        signalUnitSucceeded();
//                        closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);
                    }
                }
                catch (Exception ex)
                {
                    if (OBConfigManager.sharedManager.isDebugEnabled())
                    {
                        Toast.makeText(MainActivity.mainActivity, unit.target + " failed to open.", Toast.LENGTH_LONG).show();
                    }
                    Logger logger = Logger.getAnonymousLogger();
                    logger.log(Level.SEVERE, "Error in runOnMainThread", ex);

                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    ex.printStackTrace(pw);
                    currentUnitInstance.addExtraData("error", sw.toString());

                    OBConfigManager.sharedManager.updateConfigPaths(lastAppCode, false, lang);
                    openingCallback.run(currentUnitInstance, false);
                    signalUnitSucceeded();
//                    closeCurrentUnitInstance(OCM_MlUnitInstance.STATUS_FAILURE, null);

                }
            }
        }.run();
    }

    public void startSectionByUnit(final OCM_MlUnit unit, boolean studyMode, final SectionOpeningCallback openingCallback)
    {
        int typeId = OCM_MlUnitInstance.INSTANCE_TYPE_COMMUNITY;
        if(studyMode)
        {
            if(unit.extraunitid > 0)
                typeId = OCM_MlUnitInstance.INSTANCE_TYPE_EXTRA;
            else
                typeId = OCM_MlUnitInstance.INSTANCE_TYPE_STUDY;
        }
        startUnit(unit,typeId,openingCallback);
    }

    /**
     * Open Play Zone screen
     * @param transfer true if Play Zone will start with transfer animation (box opening)
     * @param first true if first time entering Play Zone during current session
     */
    public void startPlayZone(final boolean transfer,final boolean first)
    {
        OBAnalyticsManager.sharedManager.enteredScreen(OBAnalytics.Screen.PLAY_ZONE);
        //
        new OBRunnableSyncUI()
        {
            @Override
            public void ex ()
            {
                try
                {
                    StringBuffer stringBuffer = new StringBuffer("menu");
                    if(transfer)
                        stringBuffer.append("/intro=true");
                    if(first)
                        stringBuffer.append("/first=true");

                    String lang = OBConfigManager.sharedManager.getCurrentLanguage();
                    OBConfigManager.sharedManager.updateConfigPaths("oc-playzone", false, lang);
                    if(MainViewController().pushViewControllerWithNameConfig("OC_PlayZoneMenu","oc-playzone",false,true,stringBuffer.toString()))
                    {

                    }
                    else
                    {

                    }
                }
                catch (Exception exception)
                {
                    Logger logger = Logger.getAnonymousLogger();
                    logger.log(Level.SEVERE, "Error in runOnMainThread", exception);
                }
            }
        }.run();
    }

    /**
     * Pull list of units for current day of the week for playzone
     * @return list of units
     */
    public List<OCM_MlUnit> getUnitsForPlayzone()
    {
        return KCIS_FatController.getUnitsForPlayzone();
    }

    /**
     * Lock units are units that have to be done from time to time in Play Zone.
     * Picks unit that haven't been done in a while. Play Zone menu will lock to it.
     * @return unit id of the unit to lock to.
     */
    public String getPlayzoneLockUnitId()
    {
        int playZoneFunTime = playzoneLockTimeout * 60;
        String returnUnitId = "-1";

        return returnUnitId;
    }

    /**
     * Get list of units for library
     * @return list of levels and units for that level, there are 3 levels
     */
    public Map<Integer,List<OCM_MlUnit>> getUnitsForLibrary()
    {
        return KCIS_FatController.getUnitsForLibrary();
    }


    /*
        unit check stuff
     */

    /**
     * Checks if new session can be started, if yes, it sets up all the values for current session
     * @return
     */
    public boolean checkAndPrepareNewSession()
    {
        if(currentSessionLocked())
            return false;

        if(currentSessionStartTime == 0)
            return true;

        if(disallowEndHour == disallowStartHour)
            return false;

        Calendar currentCalendar = Calendar.getInstance();
        Calendar calendarLastSession = Calendar.getInstance();

        currentCalendar.setTimeInMillis(getCurrentTime()*1000);
        calendarLastSession.setTimeInMillis(currentSessionWorkTime*1000);

        if(currentCalendar.get(Calendar.DAY_OF_YEAR) != calendarLastSession.get(Calendar.DAY_OF_YEAR)
                || currentCalendar.get(Calendar.YEAR) != calendarLastSession.get(Calendar.YEAR))
        {
            if(currentTimeIsDirty())
            {
                // Dirty time fallback. If enough units have been done and the date has changed, move on to the next expected day
                int count = currentSessionStandardUnitCount();
                if(count < SESSION_VALID_COUNT && !communityModeActive())
                {
                    currentSessionWorkTime = getCurrentTime();
                    return false;
                }
            }
            prepareNewSession();
            return true;
        }
        return false;
    }


    /**
     * Check if current time is outside of allowed time then
     * the screen will display moon and stars(night mode)
     * @return true if locked
     */
    public boolean currentSessionLocked()
    {
        if(disallowEndHour == disallowStartHour)
            return false;

        if(currentTimeIsDirty())
            return false;

        Calendar currentCalendar = Calendar.getInstance();
        currentCalendar.setTimeInMillis(getCurrentTime()*1000);
        int hourNow = currentCalendar.get(Calendar.HOUR_OF_DAY);

        boolean hourIsBetween = (disallowEndHour > disallowStartHour && hourNow >= disallowStartHour && hourNow < disallowEndHour)
                || (disallowEndHour < disallowStartHour && (hourNow >= disallowStartHour || hourNow < disallowEndHour));
        return hourIsBetween;
    }

    /**
     * Check if current session is vailable or not
     * @return false if no session setup or current session locked
     */
    public boolean currentSessionFinished()
    {
        if(currentSessionId < 0)
            return true;

        return currentSessionEndTime > 0;
    }

    /**
     *
     * @return amount of study units completed for current session
     */
    public int currentSessionStandardUnitCount()
    {
        return KCIS_FatController.currentSessionStandardUnitCount(currentSessionId);
    }

    public void prepareNewSessionUser(int userid)
    {
        // useless
    }

    public void prepareNewSession()
    {
        prepareNewSessionUser(currentUser.userid);
    }

    public boolean currentSessionReadyToStart()
    {
        if(currentSessionLocked())
            return false;

        return currentSessionStartTime == 0;
    }

    public boolean startCurrentSession()
    {
        if(!currentSessionReadyToStart())
            return false;

        boolean needRefresh = checkAndSetupStartDay();
        currentSessionStartTime = currentSessionWorkTime = getCurrentTime();
        return needRefresh;
    }

    /**
     * Checks if no start date of the tablet usage, based on this date the units from masterlist will be picked up. If no date, set it up.
     * Start Day is different to Setup Day. Trial Start is aproximate date the trial started at. If today
     * is 14 day away from Setup Day, Start Day is setup to Setup Day. Otherwise it's set up to today.
     * This system assures that reusing different tablet will bring the child experience as close to previous progress as possible,
     * as long as it's setup to the same Start Day in xprize menu.
     * @return false if date already setup, true if date just setup
     */
    public boolean checkAndSetupStartDay()
    {
        if(startDate == null)
        {
            long trialTimestamp = OBPreferenceManager.getLongPreference(OBPreferenceManager.PREFERENCES_TRIAL_START_TIMESTAMP);

            if (trialTimestamp < 0)
            {
                long setupTimestamp = getSetupStartTimestamp();
                int days = getDaysSinceTimestamp(setupTimestamp);
                if (Math.abs(days) < 14)
                {
                    trialTimestamp = OBUtils.timestampForDateOnly(System.currentTimeMillis());
                }
                else
                {
                    trialTimestamp = setupTimestamp;
                }
                OBPreferenceManager.setPreference(OBPreferenceManager.PREFERENCES_TRIAL_START_TIMESTAMP, trialTimestamp);
                startDate = new Date(trialTimestamp);
                return true;
            }
        }
        return false;
    }

    public void loadStartDate()
    {
        long trialTimestamp = OBPreferenceManager.getLongPreference(OBPreferenceManager.PREFERENCES_TRIAL_START_TIMESTAMP);
        if (trialTimestamp > 0)
        {
            startDate = new Date(trialTimestamp);
        }
    }


    public long getSetupStartTimestamp()
    {
        long setupTimestamp = OBPreferenceManager.getLongPreference(OBPreferenceManager.PREFERENCES_SETUP_START_TIMESTAMP);
        if (setupTimestamp < 0)
        {
            // joker-code
//            Date date = Date.valueOf("2017-10-01");
            java.util.Date d = Calendar.getInstance().getTime();
            Date date = new Date(d.getTime());

            setupTimestamp = date.getTime();
        }
        return setupTimestamp;
    }


    /*
    Play zone assets functions
     */

    /**
     * Lists of various creations of the child that display at the bottom of playzone menu.
     * @return List of assets
     */
    public List<OC_PlayZoneAsset> getPlayZoneAssetForCurrentUser()
    {
        return KCIS_FatController.getPlayZoneAssetForCurrentUser();
    }

    public boolean savePlayZoneAssetForCurrentUserType(int type,String thumbnail,Map<String,String> params)
    {
        return KCIS_FatController.savePlayZoneAssetForCurrentUserType(type, thumbnail, params);
    }


    /*
    Battery actions
     */

    @Override
    public void onBatteryStatusReceived(float level, boolean charging)
    {
        checkCurrentStatus();
    }

    public void loadBatteryIcon(OBSectionController controller)
    {
        OBGroup batteryIcon = null;
        if(!controller.objectDict.containsKey("battery_icon"))
        {
            batteryIcon = controller.loadVectorWithName("battery_icon", new PointF(0.9f, 0.9f), controller.boundsf());
            batteryIcon.setScale(controller.applyGraphicScale(25)/batteryIcon.height());
            batteryIcon.setRight(controller.boundsf().right - controller.applyGraphicScale(10));
            batteryIcon.setBottom(controller.boundsf().bottom - controller.applyGraphicScale(10));
            batteryIcon.setZPosition(100);
            OBControl bar = batteryIcon.objectDict.get("level_bar");
            bar.setAnchorPoint(1,0.5f);
            controller.objectDict.put("battery_icon", batteryIcon);
            refreshBatteryStatus(controller);
        }

    }

    public void refreshBatteryStatus(OBSectionController controller)
    {
        float batteryLevel = OBSystemsManager.sharedManager.getBatteryLevel();
        boolean charging = OBSystemsManager.sharedManager.isBatteryCharging();
        setBatteryChargingLevel(batteryLevel,charging,controller);
    }

    public void setBatteryChargingLevel(float level, boolean charging, OBSectionController controller)
    {
        if(controller.objectDict.containsKey("battery_icon"))
        {
            OBGroup batteryIcon = (OBGroup)controller.objectDict.get("battery_icon");
            batteryIcon.hideMembers("level_.*");
            if(charging)
                batteryIcon.objectDict.get("level_charging").show();

            if(level > 20.0)
            {
                OBControl bar = batteryIcon.objectDict.get("level_bar");
                bar.setScaleX(OB_Maths.clamp01(level/100.0f));
                bar.show();
            }
            else
            {
                batteryIcon.objectDict.get("level_low").show();
            }
        }
    }

    public boolean batteryStatusLow()
    {
        float batteryLevel = OBSystemsManager.sharedManager.getBatteryLevel();
        return batteryLevel <= lockBatteryLevel;
    }

    public void deleteDBProgressAndReboot()
    {
//        DBSQL.deleteDB();
        MainActivity.mainActivity.restartApplication();
    }

    /*
    extra data collection for units
     */

    public boolean shouldCollectMiscData()
    {
        return true;
    }

    public void collectMiscData(String tag, Object data)
    {
        if(currentUnitInstance != null)
            currentUnitInstance.addExtraData(tag, data);
    }

    /*
    extra units handling
     */

    public void saveExtraUnitsForCurrentUser( List<Integer> unitList)
    {
        KCIS_FatController.saveExtraUnits(menu, unitList);
    }

    public void testExtraUnits()
    {
        if(currentUnitInstance.mlUnit.typeid == OCM_MlUnit.TYPE_DIAGNOSTIC)
        {
            List<Integer> units = new ArrayList<>();
            for(int i=0; i<10; i++)
                units.add(5);

            saveExtraUnitsForCurrentUser(units);
        }
    }


    public List<OCM_MlUnit> getUnitsForWeek(int start, int end)
    {
        List<OCM_MlUnit> result = new ArrayList<>();
        return null;
    }

}