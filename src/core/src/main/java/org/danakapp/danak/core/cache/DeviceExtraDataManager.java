package org.danakapp.danak.core.cache;

import android.content.Context;
import android.content.SharedPreferences;

import javax.annotation.Nullable;

/**
 * The DeviceExtraDataManager class is responsible for managing extra data related to device.
 */
public class DeviceExtraDataManager {
    private final String GENERAL_INFO = "device_general_info";
    private final String DEVICE_IDENTIFIER = "device_identifier";
    private final String DEVICE_UNIVERSAL_ID = "device_universal_id";
    private final SharedPreferences generalInfoPrefs;

    /**
     * The DeviceExtraDataManager class is responsible for managing extra data related to device.
     */
    protected DeviceExtraDataManager(Context context) {
        this.generalInfoPrefs = context.getSharedPreferences(GENERAL_INFO, Context.MODE_PRIVATE);
    }

    /**
     * Retrieve device identifier from shared preferences.
     *
     * @return The device identifier, null if no identifier is set.
     */
    public String getDeviceIdentifier() {
        return generalInfoPrefs.getString(DEVICE_IDENTIFIER, null);
    }

    /**
     * Sets device identifier into shared preferences.
     *
     * @param identifier The device identifier.
     */
    public void setDeviceIdentifier(String identifier) {
        generalInfoPrefs.edit().putString(DEVICE_IDENTIFIER, identifier).apply();
    }

    /**
     * Retrieve device universal id from shared preferences.
     *
     * @return The device universal id, -1 if no universal id is set.
     */
    public long getDeviceUniversalId() {
        return generalInfoPrefs.getLong(DEVICE_UNIVERSAL_ID, -1);
    }

    public void setDeviceUniversalId(long universalId) {
        generalInfoPrefs.edit().putLong(DEVICE_UNIVERSAL_ID, universalId).apply();
    }
}
