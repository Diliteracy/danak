package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import javax.annotation.Nullable;

/**
 * The AppVersionExtraDataManager class is responsible for managing extra data related to app versions.
 */
public class AppVersionExtraDataManager {
    private final String GENERAL_INFO = "app_version_general_info";
    private final String AVAILABLE_UPDATE_VERSION_CODE = "available_update_version_code";
    private final String AVAILABLE_UPDATE_VERSION_NAME = "available_update_version_name";
    private final String ASK_TO_UPDATE_REMINDER = "ask_to_update_reminder";
    private final SharedPreferences generalInfoPrefs;

    /**
     * The AppVersionExtraDataManager class is responsible for managing extra data related to app versions.
     */
    protected AppVersionExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
    }


    /**
     * Sets the available update version code and name.
     *
     * @param updateVersionCode The update version code.
     * @param updateVersionName The update version name.
     */
    public void setAvailableUpdateVersion(int updateVersionCode, String updateVersionName) {
        generalInfoPrefs
                .edit()
                .putInt(AVAILABLE_UPDATE_VERSION_CODE, updateVersionCode)
                .putString(AVAILABLE_UPDATE_VERSION_NAME, updateVersionName)
                .apply();
    }

    /**
     * Gets the available update version code.
     *
     * @return The available update version code.
     */
    public int getAvailableUpdateVersionCode() {
        return generalInfoPrefs.getInt(AVAILABLE_UPDATE_VERSION_CODE, -1);
    }

    /**
     * Gets the available update version name.
     *
     * @return The available update version name.
     */
    public @Nullable String getAvailableUpdateVersionName() {
        return generalInfoPrefs.getString(AVAILABLE_UPDATE_VERSION_NAME, null);
    }

    /**
     * Sets the ask to update reminder day.
     *
     * @param reminderDay The reminder day.
     */
    public void setAskToUpdateReminder(long reminderDay) {
        generalInfoPrefs.edit().putLong(ASK_TO_UPDATE_REMINDER, reminderDay).apply();
    }

    /**
     * Gets the ask to update reminder day.
     *
     * @return The ask to update reminder day.
     */
    public long getAskToUpdateReminder() {
        return generalInfoPrefs.getLong(ASK_TO_UPDATE_REMINDER, -1L);
    }
}
