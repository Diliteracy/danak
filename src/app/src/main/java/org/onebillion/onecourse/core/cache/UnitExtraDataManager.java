package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class UnitExtraDataManager {
    private final String SHARED_PREFERENCES_NAME = "unit_extra_data";
    private final String ACTIVE_STUDY_LIST = "active_study_list";
    private final String CURRENT_STUDY_UNIT_INDEX = "current_study_unit_index";
    private final String SHOULD_UPDATE_UNITS_IN_DB = "should_update_units_in_db";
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

    public void setCurrentStudyUnitIndex(int index) {
        prefs.edit().putInt(CURRENT_STUDY_UNIT_INDEX, index).apply();
    }

    public int getCurrentStudyUnitIndex() {
        return prefs.getInt(CURRENT_STUDY_UNIT_INDEX, 1);
    }

    public void setShouldUpdateUnitsInDb(boolean shouldUpdateUnitsInDb) {
        prefs.edit().putBoolean(SHOULD_UPDATE_UNITS_IN_DB, shouldUpdateUnitsInDb).apply();
    }

    public boolean shouldUpdateUnitsInDb() {
        return prefs.getBoolean(SHOULD_UPDATE_UNITS_IN_DB, false);
    }
}
