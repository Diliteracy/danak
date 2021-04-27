package org.onebillion.onecourse.core.cache;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class UnitExtraDataManager {
    private final String SHARED_PREFERENCES_NAME = "unit_extra_data";
    private final String ACTIVE_STUDY_LIST_OF_USER = "active_study_list_of_user_";
    private final String CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER = "current_study_unit_index_of_list_of_user_";
    private final String SHOULD_UPDATE_UNITS_IN_DB = "should_update_units_in_db";
    private final String LAST_WORK_DAY_OF_LIST_OF_USER = "last_work_day_of_list_of_user_";
    private final String IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER = "is_work_day_completed_of_list_of_user_";
    private final String CURRENT_USER = "current_user";
    private final String LISTENED_STORIES = "listened_stories";
    private final String LAST_REACHED_LEVEL_OF_LIST_OF_USER_ = "last_reached_level_of_list_of_user_";
    private final SharedPreferences prefs;

    protected UnitExtraDataManager(Activity activity) {
        this.prefs = activity.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public void setActiveStudyList(long userId, long listId) {
        prefs.edit().putLong(ACTIVE_STUDY_LIST_OF_USER + userId, listId).apply();
    }

    public long getActiveStudyList(long userId) {
        return prefs.getLong(ACTIVE_STUDY_LIST_OF_USER + userId, -1);
    }

    public void setCurrentStudyUnitIndex(long userId, long listId, int index) {
        prefs.edit().putInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER + listId + "_" + userId,
                index).apply();
    }

    public int getCurrentStudyUnitIndex(long userId, long listId) {
        return prefs.getInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER + listId + "_" + userId, 0);
    }

    public void setShouldUpdateUnitsInDb(boolean shouldUpdateUnitsInDb) {
        prefs.edit().putBoolean(SHOULD_UPDATE_UNITS_IN_DB, shouldUpdateUnitsInDb).apply();
    }

    public boolean shouldUpdateUnitsInDb() {
        return prefs.getBoolean(SHOULD_UPDATE_UNITS_IN_DB, false);
    }

    public void setLastWorkDay(long userId, long listId, long day) {
        prefs.edit().putLong(LAST_WORK_DAY_OF_LIST_OF_USER + listId + "_" + userId, day).apply();
    }

    public long getLastWorkDay(long userId, long listId) {
        return prefs.getLong(LAST_WORK_DAY_OF_LIST_OF_USER + listId + "_" + userId, -1);
    }

    public void setWorkDayCompleted(long userId, long listId, boolean isComplete) {
        prefs.edit().putBoolean(IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER + listId + "_" + userId,
                isComplete).apply();
    }

    public boolean isWorkDayCompleted(long userId, long listId) {
        return prefs.getBoolean(IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER + listId + "_" + userId,
                false);
    }

    public void setCurrentUser(long userId) {
        prefs.edit().putLong(CURRENT_USER, userId).apply();
    }

    public long getCurrentUser() {
        return prefs.getLong(CURRENT_USER, -1);
    }

    public void setLastReachedLevel(long userId, long listId, int level) {
        prefs.edit().putInt(LAST_REACHED_LEVEL_OF_LIST_OF_USER_ + listId + "_" + userId, level).apply();
    }

    public int getLastReachedLevel(long userId, long listId) {
        return prefs.getInt(LAST_REACHED_LEVEL_OF_LIST_OF_USER_ + listId + "_" + userId, 0);
    }

    public void addListenedStory(String storyUnitId) {
        List<String> stories = new ArrayList<>();
        String json = prefs.getString(LISTENED_STORIES, "");
        if (!json.equals("")) {
            stories = new Gson().fromJson(json, List.class);
        }
        stories.add(storyUnitId);
        prefs.edit().putString(LISTENED_STORIES, new Gson().toJson(stories)).apply();
    }

    public List<String> getListenedStories() {
        List<String> stories = new ArrayList<>();
        String json = prefs.getString(LISTENED_STORIES, "");
        if (!json.equals("")) {
            stories = new Gson().fromJson(json, List.class);
        }
        return stories;
    }
}
