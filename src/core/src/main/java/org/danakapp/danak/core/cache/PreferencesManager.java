package org.danakapp.danak.core.cache;

import android.content.Context;

/**
 * The PreferencesManager class is responsible for managing preferences related to the application.
 * It provides access to various data managers for different types of preferences.
 * This class follows the singleton design pattern to ensure that only one instance of the PreferencesManager is created.
 */
public class PreferencesManager {
    private static PreferencesManager instance;
    private final PlayZoneMediaManager playZoneMediaManager;
    private final UnitExtraDataManager unitExtraDataManager;
    private final AssetsExtraDataManager assetsExtraDataManager;
    private final AppVersionExtraDataManager appVersionExtraDataManager;
    private final DeviceExtraDataManager deviceExtraDataManager;

    /**
     * Private constructor to prevent direct instantiation of the PreferencesManager class.
     * Initializes the data managers with the provided context.
     *
     * @param context The application context.
     */
    private PreferencesManager(Context context) {
        playZoneMediaManager = new PlayZoneMediaManager(context);
        unitExtraDataManager = new UnitExtraDataManager(context);
        assetsExtraDataManager = new AssetsExtraDataManager(context);
        appVersionExtraDataManager = new AppVersionExtraDataManager(context);
        deviceExtraDataManager = new DeviceExtraDataManager(context);
    }

    /**
     * Creates a new instance of the PreferencesManager class with the provided context.
     * This method should be called before accessing the PreferencesManager instance.
     *
     * @param context The application context.
     */
    public static void createInstance(Context context) {
        instance = new PreferencesManager(context);
    }

    /**
     * Returns the singleton instance of the PreferencesManager class.
     *
     * @return The PreferencesManager instance.
     */
    public static PreferencesManager getInstance() {
        return instance;
    }

    /**
     * Returns the PlayZoneMediaManager instance.
     *
     * @return The PlayZoneMediaManager instance.
     */
    public PlayZoneMediaManager getPlayZoneMediaManager() {
        return playZoneMediaManager;
    }

    /**
     * Returns the UnitExtraDataManager instance.
     *
     * @return The UnitExtraDataManager instance.
     */
    public UnitExtraDataManager getUnitExtraDataManager() {
        return unitExtraDataManager;
    }

    /**
     * Returns the AssetsExtraDataManager instance.
     *
     * @return The AssetsExtraDataManager instance.
     */
    public AssetsExtraDataManager getAssetsExtraDataManager() {
        return assetsExtraDataManager;
    }

    /**
     * Returns the AppVersionExtraDataManager instance.
     *
     * @return The AppVersionExtraDataManager instance.
     */
    public AppVersionExtraDataManager getAppVersionExtraDataManager() {
        return appVersionExtraDataManager;
    }

    /**
     * Returns the DeviceExtraDataManager instance.
     *
     * @return The DeviceExtraDataManager instance.
     */
    public DeviceExtraDataManager getDeviceExtraDataManager() {
        return deviceExtraDataManager;
    }
}
