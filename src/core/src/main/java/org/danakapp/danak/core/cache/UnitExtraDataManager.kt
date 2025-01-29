package org.danakapp.danak.core.cache

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

/**
 * The UnitExtraDataManager class is responsible for managing preferences related to study units.
 * It provides methods to set and retrieve active study lists and current study unit indexes.
 */
class UnitExtraDataManager(context: Context) {
    private val activeStudyListOfUserKey = "active_study_list_of_user_"
    private val currentStudyUnitIndexOfListOfUserKey =
        "current_study_unit_index_of_list_of_user_"
    private val shouldUpdateUnitsInDbKey = "should_update_units_in_db"
    private val lastWorkDayOfListOfUserKey = "last_work_day_of_list_of_user_"
    private val isWorkDayCompletedOfListOfUserKey = "is_work_day_completed_of_list_of_user_"
    private val currentUserKey = "current_user"
    private val lastReachedLevelOfListOfUserKey = "last_reached_level_of_list_of_user_"
    private val shouldShowAboutUsKey = "should_show_about_us_page"
    private val unitIndexInGridMenuKey = "unit_index_in_grid_menu"
    private val prefs: SharedPreferences =
        context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    /**
     * Sets the active study list for the specified user.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    fun setActiveStudyList(userId: Long, listId: Long) {
        prefs.edit().putLong(activeStudyListOfUserKey + userId, listId).apply()
    }

    /**
     * Retrieves the active study list for the specified user.
     *
     * @param userId The ID of the user.
     * @return The ID of the active study list, or -1 if not found.
     */
    fun getActiveStudyList(userId: Long): Long {
        return prefs.getLong(activeStudyListOfUserKey + userId, -1)
    }

    /**
     * Sets the current study unit index for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param index  The index of the current study unit.
     */
    fun setCurrentStudyUnitIndex(userId: Long, listId: Long, index: Int) {
        prefs.edit().putInt(
            currentStudyUnitIndexOfListOfUserKey + listId + "_" + userId,
            index
        ).apply()
    }

    /**
     * Retrieves the current study unit index for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The index of the current study unit, or 1 if not found.
     */
    fun getCurrentStudyUnitIndex(userId: Long, listId: Long): Int {
        return prefs.getInt(currentStudyUnitIndexOfListOfUserKey + listId + "_" + userId, 1)
    }

    /**
     * Sets whether units should be updated in the database.
     *
     * @param shouldUpdateUnitsInDb Whether units should be updated in the database.
     */
    fun setShouldUpdateUnitsInDb(shouldUpdateUnitsInDb: Boolean) {
        prefs.edit().putBoolean(shouldUpdateUnitsInDbKey, shouldUpdateUnitsInDb).apply()
    }

    /**
     * Checks if units should be updated in the database.
     *
     * @return True if units should be updated, false otherwise.
     */
    fun shouldUpdateUnitsInDb(): Boolean {
        return prefs.getBoolean(shouldUpdateUnitsInDbKey, false)
    }

    /**
     * Sets the last work day for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param day    The last work day.
     */
    fun setLastWorkDay(userId: Long, listId: Long, day: Long) {
        prefs.edit().putLong(lastWorkDayOfListOfUserKey + listId + "_" + userId, day).apply()
    }

    /**
     * Retrieves the last work day for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The last work day, or -1 if not found.
     */
    fun getLastWorkDay(userId: Long, listId: Long): Long {
        return prefs.getLong(lastWorkDayOfListOfUserKey + listId + "_" + userId, -1)
    }

    /**
     * Sets whether the work day is completed for the specified user and study list.
     *
     * @param userId     The ID of the user.
     * @param listId     The ID of the study list.
     * @param isComplete True if the work day is completed, false otherwise.
     */
    fun setWorkDayCompleted(userId: Long, listId: Long, isComplete: Boolean) {
        prefs.edit().putBoolean(
            isWorkDayCompletedOfListOfUserKey + listId + "_" + userId,
            isComplete
        ).apply()
    }

    /**
     * Checks if the work day is completed for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return True if the work day is completed, false otherwise.
     */
    fun isWorkDayCompleted(userId: Long, listId: Long): Boolean {
        return prefs.getBoolean(
            isWorkDayCompletedOfListOfUserKey + listId + "_" + userId,
            false
        )
    }

    /**
     * Retrieves the current user.
     *
     * @return The ID of the current user, or -1 if not found.
     */
    fun getCurrentUser() = prefs.getLong(currentUserKey, -1)

    /**
     * Sets the current user.
     *
     * @param userId The ID of the user.
     */
    fun setCurrentUser(userId: Long) = prefs.edit().putLong(currentUserKey, userId).apply()

    /**
     * Retrieves the current user as a flow.
     *
     * @return A channelFlow that sends current value of currentUser.
     */
    fun getCurrentUserAsFlow() = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == currentUserKey) {
                trySend(prefs.getLong(currentUserKey, -1))
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        if (prefs.contains(currentUserKey)) {
            send(prefs.getLong(currentUserKey, -1))
        }
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    /**
     * Sets the last reached level for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param level  The last reached level.
     */
    fun setLastReachedLevel(userId: Long, listId: Long, level: Int) {
        prefs.edit().putInt(lastReachedLevelOfListOfUserKey + listId + "_" + userId, level)
            .apply()
    }

    /**
     * Retrieves the last reached level for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return The last reached level, or 0 if not found.
     */
    fun getLastReachedLevel(userId: Long, listId: Long): Int {
        return prefs.getInt(lastReachedLevelOfListOfUserKey + listId + "_" + userId, 0)
    }

    /**
     * Sets whether the about us should be shown.
     *
     * @param shouldShowAboutUs True if the about us should be shown, false otherwise.
     */
    fun setShouldShowAboutUs(shouldShowAboutUs: Boolean) {
        prefs.edit().putBoolean(shouldShowAboutUsKey, shouldShowAboutUs).apply()
    }

    /**
     * Checks if the about us should be shown.
     *
     * @return True if the about us should be shown, false otherwise.
     */
    fun shouldShowAboutUs(): Boolean {
        return prefs.getBoolean(shouldShowAboutUsKey, true)
    }

    /**
     * Adds a completed grid menu unit index for the specified user and study list.
     *
     * @param unitIndex The unit index to add.
     * @param userId    The ID of the user.
     * @param listId    The ID of the study list.
     */
    fun addCompletedGridMenuUnitIndex(unitIndex: Int, userId: Long, listId: Long) {
        val gson = Gson()
        val unitIndexes = getCompletedGridMenuUnitIndexes(userId, listId)
        unitIndexes.removeAll(listOf(unitIndex))
        unitIndexes.add(unitIndex)
        val json = gson.toJson(unitIndexes)
        prefs.edit().putString(unitIndexInGridMenuKey + "_" + listId + userId, json).apply()
    }

    /**
     * Retrieves the completed grid menu unit indexes for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @return A list of completed unit indexes.
     */
    fun getCompletedGridMenuUnitIndexes(userId: Long, listId: Long): MutableList<Int> {
        val json = prefs.getString(unitIndexInGridMenuKey + "_" + listId + userId, "")
        val gson = Gson()
        val type = object : TypeToken<ArrayList<Int?>?>() {}.type
        val result = gson.fromJson<MutableList<Int>>(json, type)
        return result ?: ArrayList()
    }

    /**
     * Resets the completed grid menu unit indexes for the specified user and study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    fun resetCompletedGridMenuUnitIndexes(userId: Long, listId: Long) {
        prefs.edit().putString(unitIndexInGridMenuKey + "_" + listId + userId, "").apply()
    }

    companion object {
        const val SHARED_PREFERENCES_NAME: String = "unit_extra_data"
    }
}
