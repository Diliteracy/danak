package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The UnitExtraDataManager class is responsible for managing preferences related to study units.
 * It provides methods to set and retrieve active study lists and current study unit indexes.
 */
public class UnitExtraDataManager {
    public static final String SHARED_PREFERENCES_NAME = "unit_extra_data";
    private final String ACTIVE_STUDY_LIST_OF_USER = "active_study_list_of_user_";
    private final String CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER = "current_study_unit_index_of_list_of_user_";
    private final String SHOULD_UPDATE_UNITS_IN_DB = "should_update_units_in_db";
    private final String LAST_WORK_DAY_OF_LIST_OF_USER = "last_work_day_of_list_of_user_";
    private final String IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER = "is_work_day_completed_of_list_of_user_";
    private final String CURRENT_USER = "current_user";
    private final String LAST_REACHED_LEVEL_OF_LIST_OF_USER_ = "last_reached_level_of_list_of_user_";
    private final String SHOULD_SHOW_ABOUT_US = "should_show_about_us_page";
    private final String UNIT_INDEX_IN_GRID_MENU = "unit_index_in_grid_menu";
    private final SharedPreferences prefs;


    /**
     * Constructs a new UnitExtraDataManager with the provided context.
     *
     * @param context The application context.
     */
    protected UnitExtraDataManager(Context context) {
        this.prefs = context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Sets the active study list for the specified user.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    public void setActiveStudyList(long userId, long listId) {
        prefs.edit().putLong(ACTIVE_STUDY_LIST_OF_USER + userId, listId).apply();
    }

    /**
     * Retrieves the active study list for the specified user.
     *
     * @param userId The ID of the user.
     * @return The ID of the active study list, or -1 if not found.
     */
    public long getActiveStudyList(long userId) {
        return prefs.getLong(ACTIVE_STUDY_LIST_OF_USER + userId, -1);
    }

    /**
     * Sets the current study unit index for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param index  The index of the current study unit.
     */
    public void setCurrentStudyUnitIndex(long userId, long listId, int index) {
        prefs.edit().putInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER + listId + "_" + userId,
                index).apply();
    }

    /**
     * Retrieves the current study unit index for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The index of the current study unit, or 1 if not found.
     */
    public int getCurrentStudyUnitIndex(long userId, long listId) {
        return prefs.getInt(CURRENT_STUDY_UNIT_INDEX_OF_LIST_OF_USER + listId + "_" + userId, 1);
    }

    /**
     * Sets whether units should be updated in the database.
     *
     * @param shouldUpdateUnitsInDb Whether units should be updated in the database.
     */
    public void setShouldUpdateUnitsInDb(boolean shouldUpdateUnitsInDb) {
        prefs.edit().putBoolean(SHOULD_UPDATE_UNITS_IN_DB, shouldUpdateUnitsInDb).apply();
    }

    /**
     * Checks if units should be updated in the database.
     *
     * @return True if units should be updated, false otherwise.
     */
    public boolean shouldUpdateUnitsInDb() {
        return prefs.getBoolean(SHOULD_UPDATE_UNITS_IN_DB, false);
    }

    /**
     * Sets the last work day for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param day    The last work day.
     */
    public void setLastWorkDay(long userId, long listId, long day) {
        prefs.edit().putLong(LAST_WORK_DAY_OF_LIST_OF_USER + listId + "_" + userId, day).apply();
    }

    /**
     * Retrieves the last work day for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The last work day, or -1 if not found.
     */
    public long getLastWorkDay(long userId, long listId) {
        return prefs.getLong(LAST_WORK_DAY_OF_LIST_OF_USER + listId + "_" + userId, -1);
    }

    /**
     * Sets whether the work day is completed for the specified user and study list.
     *
     * @param userId     The ID of the user.
     * @param listId     The ID of the study list.
     * @param isComplete True if the work day is completed, false otherwise.
     */
    public void setWorkDayCompleted(long userId, long listId, boolean isComplete) {
        prefs.edit().putBoolean(IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER + listId + "_" + userId,
                isComplete).apply();
    }

    /**
     * Checks if the work day is completed for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return True if the work day is completed, false otherwise.
     */
    public boolean isWorkDayCompleted(long userId, long listId) {
        return prefs.getBoolean(IS_WORK_DAY_COMPLETED_OF_LIST_OF_USER + listId + "_" + userId,
                false);
    }


    /**
     * Sets the current user.
     *
     * @param userId The ID of the user.
     */
    public void setCurrentUser(long userId) {
        prefs.edit().putLong(CURRENT_USER, userId).apply();
    }

    /**
     * Retrieves the current user.
     *
     * @return The ID of the current user, or -1 if not found.
     */
    public long getCurrentUser() {
        return prefs.getLong(CURRENT_USER, -1);
    }

    /**
     * Sets the last reached level for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param level  The last reached level.
     */
    public void setLastReachedLevel(long userId, long listId, int level) {
        prefs.edit().putInt(LAST_REACHED_LEVEL_OF_LIST_OF_USER_ + listId + "_" + userId, level).apply();
    }

    /**
     * Retrieves the last reached level for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The last reached level, or 0 if not found.
     */
    public int getLastReachedLevel(long userId, long listId) {
        return prefs.getInt(LAST_REACHED_LEVEL_OF_LIST_OF_USER_ + listId + "_" + userId, 0);
    }

    /**
     * Sets whether the about us should be shown.
     *
     * @param shouldShowAboutUs True if the about us should be shown, false otherwise.
     */
    public void setShouldShowAboutUs(boolean shouldShowAboutUs) {
        prefs.edit().putBoolean(SHOULD_SHOW_ABOUT_US, shouldShowAboutUs).apply();
    }

    /**
     * Checks if the about us should be shown.
     *
     * @return True if the about us should be shown, false otherwise.
     */
    public boolean shouldShowAboutUs() {
        return prefs.getBoolean(SHOULD_SHOW_ABOUT_US, true);
    }

    /**
     * Adds a completed grid menu unit index for the specified user and study list.
     *
     * @param unitIndex The unit index to add.
     * @param userId    The ID of the user.
     * @param listId    The ID of the study list.
     */
    public void addCompletedGridMenuUnitIndex(int unitIndex, long userId, long listId) {
        Gson gson = new Gson();
        List<Integer> unitIndexes = getCompletedGridMenuUnitIndexes(userId, listId);
        unitIndexes.removeAll(Collections.singletonList(unitIndex));
        unitIndexes.add(unitIndex);
        String json = gson.toJson(unitIndexes);
        prefs.edit().putString(UNIT_INDEX_IN_GRID_MENU + "_" + listId + userId, json).apply();
    }

    /**
     * Retrieves the completed grid menu unit indexes for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return A list of completed unit indexes.
     */
    public List<Integer> getCompletedGridMenuUnitIndexes(long userId, long listId) {
        String json = prefs.getString(UNIT_INDEX_IN_GRID_MENU + "_" + listId + userId, "");
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<Integer>>() {
        }.getType();
        List<Integer> result = gson.fromJson(json, type);
        if (result == null)
            return new ArrayList<>();
        else
            return result;
    }

    /**
     * Resets the completed grid menu unit indexes for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    public void resetCompletedGridMenuUnitIndexes(long userId, long listId) {
        prefs.edit().putString(UNIT_INDEX_IN_GRID_MENU + "_" + listId + userId, "").apply();
    }
}
