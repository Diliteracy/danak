package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class UnitExtraDataManager {
    private final String SHARED_PREFERENCES_NAME = "unit_extra_data";
    private final String ACTIVE_STUDY_LIST = "active_study_list";
    private final String CURRENT_STUDY_UNIT_INDEX_OF_LIST = "current_study_unit_index_of_list_";
    private final String SHOULD_UPDATE_UNITS_IN_DB = "should_update_units_in_db";
    private final String LAST_COMPLETED_DAY_OF_LIST = "last_completed_day_of_list_";
    private final String IS_WORK_DAY_COMPLETED_OF_LIST = "is_work_day_completed_of_list_";
    private final SharedPreferences prefs;

    protected UnitExtraDataManager(Activity activity) {
        this.prefs = activity.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public void setActiveStudyList(long listId) {
        prefs.edit().putLong(ACTIVE_STUDY_LIST, listId).apply();
    }

    public long getActiveStudyList() {
        return prefs.getLong(ACTIVE_STUDY_LIST, -1);
    }

    public void setCurrentStudyUnitIndexForList(long listId, int index) {
        prefs.edit().putInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST + listId, index).apply();
    }

    public int getCurrentStudyUnitIndexOfList(long listId) {
        return prefs.getInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST + listId, 1);
    }

    public void setShouldUpdateUnitsInDb(boolean shouldUpdateUnitsInDb) {
        prefs.edit().putBoolean(SHOULD_UPDATE_UNITS_IN_DB, shouldUpdateUnitsInDb).apply();
    }

    public boolean shouldUpdateUnitsInDb() {
        return prefs.getBoolean(SHOULD_UPDATE_UNITS_IN_DB, false);
    }

    public void setLastWorkDayForList(long listId, long day) {
        prefs.edit().putLong(LAST_COMPLETED_DAY_OF_LIST + listId, day).apply();
    }

    public long getLastWorkDayOfList(long listId) {
        return prefs.getLong(LAST_COMPLETED_DAY_OF_LIST + listId, -1);
    }

    public void setWorkDayCompletedForList(long listId) {
        prefs.edit().putBoolean(IS_WORK_DAY_COMPLETED_OF_LIST + listId, true).apply();
    }

    public boolean isWorkDayCompletedOfList(long listId) {
        return prefs.getBoolean(IS_WORK_DAY_COMPLETED_OF_LIST + listId, false);
    }
}
