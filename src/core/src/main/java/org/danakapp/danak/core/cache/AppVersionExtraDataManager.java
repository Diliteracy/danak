package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import javax.annotation.Nullable;

public class AppVersionExtraDataManager {
    private final String GENERAL_INFO = "app_version_general_info";
    private final String AVAILABLE_UPDATE_VERSION_CODE = "available_update_version_code";
    private final String AVAILABLE_UPDATE_VERSION_NAME = "available_update_version_name";
    private final String ASK_TO_UPDATE_REMINDER = "ask_to_update_reminder";
    private final SharedPreferences generalInfoPrefs;

    protected AppVersionExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
    }

    public void setAvailableUpdateVersion(int updateVersionCode, String updateVersionName) {
        generalInfoPrefs
                .edit()
                .putInt(AVAILABLE_UPDATE_VERSION_CODE, updateVersionCode)
                .putString(AVAILABLE_UPDATE_VERSION_NAME, updateVersionName)
                .apply();
    }

    public int getAvailableUpdateVersionCode() {
        return generalInfoPrefs.getInt(AVAILABLE_UPDATE_VERSION_CODE, -1);
    }

    public @Nullable String getAvailableUpdateVersionName() {
        return generalInfoPrefs.getString(AVAILABLE_UPDATE_VERSION_NAME, null);
    }

    public void setAskToUpdateReminder(long reminderDay) {
        generalInfoPrefs.edit().putLong(ASK_TO_UPDATE_REMINDER, reminderDay).apply();
    }

    public long getAskToUpdateReminder() {
        return generalInfoPrefs.getLong(ASK_TO_UPDATE_REMINDER, -1L);
    }
}
