package org.onebillion.onecourse.utils;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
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

import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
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

public class OCM_FatController_RemoveWeek_Backup extends OBFatController implements OBSystemsManager.TimeSynchronizationReceiver {




    public long sessionSegmentLastActive;





    public void userActivityOccurred(long systime) {
        sessionSegmentLastActive = systime;
    }



    //    joker-code
    public int getCurrentDay() {
        if (startDate == null)
            return 1;
        if (!currentTimeIsDirty()) {
            return currentSessionDay == 0 ? 1 : currentSessionDay;
        }
        return currentSessionDay;
    }

    //    joker-code
    private int getLastSessionDayFromDB() {
        DBSQL db = null;
        try {
            db = new DBSQL(false);
            Cursor cursor = db.prepareRawQuery(
                    String.format("SELECT sessionid, startTime, endTime, workTime, day FROM %s WHERE userid = ? ORDER BY sessionid DESC LIMIT 1",
                            DBSQL.TABLE_SESSIONS),
                    Collections.singletonList(String.valueOf(currentUser.userid))
            );
            if (cursor.moveToFirst()) {
                return cursor.getInt(cursor.getColumnIndex("day"));
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null)
                db.close();
        }
        return 0;
    }

    //    joker-code
//    private int getCurrentSessionDay() {
//        int lastSessionDay = getLastSessionDayFromDB();
//        return lastSessionDay == 0 ? 1 : lastSessionDay;
//    }
    //    joker-code
    private int getNextSessionDay() {
        int lastSessionDay = getLastSessionDayFromDB();
        if (lastSessionDay == 0) {
            return 1;
        }
        final double MS_IN_DAY = 86400000;
        double startDate_DaysSinceEpoch = startDate.getTime() / MS_IN_DAY;
        double now_DaysSinceEpoch = (getCurrentTime() * 1000) / MS_IN_DAY;
        if (now_DaysSinceEpoch < startDate_DaysSinceEpoch) {
            return 1;
        }
        if (now_DaysSinceEpoch - startDate_DaysSinceEpoch > 1) {
            return lastSessionDay + 1;
        }
        return lastSessionDay;
    }

    /**
     * Get amount of days since the first day of usage(Start Day). This is the base for calculations
     * of current weeks and masterlist weeks below.
     *
     * @return days since Start Day starting from 1(1 is Start Day)
     */
//    joker-comment
//    public int getDaysSinceStartDate()
//    {
//        if(startDate == null)
//            return 1;
//
//        int currentDay = getDaysSinceTimestamp(startDate.getTime());
//        if (currentDay > 0)
//            return currentDay + 1;
//        else
//            return 1;
//    }


    /**
     * Current week since Start Day.
     *
     * @return int starting from 1(first week of usage)
     */
    public int getCurrentWeek() {
        return (int) Math.ceil(getCurrentDay() / 7.0f);
    }



    /**
     * Get day for study masterlist.
     * This day loops up back to studyListLoopWeek once the date is beyond the length of masterlist
     *
     * @return int day number since start date
     */
    public int getMasterlistDay() {
        int lastDay = currentStudyListMaxWeek * 7;
        int currentDay = getCurrentDay();
        if (currentDay <= lastDay) {
            return currentDay;
        } else {
            int currentRestartWeek = studyListLoopWeek;
            if (currentRestartWeek > currentStudyListMaxWeek)
                currentRestartWeek = 1;
            int restartDay = (currentRestartWeek - 1) * 7 + 1;
            return restartDay + ((currentDay - lastDay - 1) % (lastDay - restartDay + 1));
        }
    }




//    joker
//    public int getMasterlistWeek() {
//        return (int) Math.ceil(getMasterlistDay() / 7.0f);
//    }




    /*
    callbacks
     */





    /*
    extra data collection for units
     */

    public boolean shouldCollectMiscData() {
        return true;
    }

    public void collectMiscData(String tag, Object data) {
        if (currentUnitInstance != null)
            currentUnitInstance.addExtraData(tag, data);
    }

}
