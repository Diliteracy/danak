package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

public class UnitExtraDataManager {
    private final String SHARED_PREFERENCES_NAME = "unit_extra_data";
    private final String ACTIVE_STUDY_LIST = "active_study_list";
    private final String CURRENT_STUDY_UNIT_INDEX = "current_study_unit_index";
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
}
