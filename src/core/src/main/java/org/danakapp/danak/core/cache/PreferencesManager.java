package org.danakapp.danak.core.cache;

import android.content.Context;

public class PreferencesManager {
    private static PreferencesManager instance;
    private final PlayZoneMediaManager playZoneMediaManager;
    private final UnitExtraDataManager unitExtraDataManager;
    private final AssetsExtraDataManager assetsExtraDataManager;
    private final AppVersionExtraDataManager appVersionExtraDataManager;

    private PreferencesManager(Context context) {
        playZoneMediaManager = new PlayZoneMediaManager(context);
        unitExtraDataManager = new UnitExtraDataManager(context);
        assetsExtraDataManager = new AssetsExtraDataManager(context);
        appVersionExtraDataManager = new AppVersionExtraDataManager(context);
    }

    public static void createInstance(Context context) {
        instance = new PreferencesManager(context);
    }

    public static PreferencesManager getInstance() {
        return instance;
    }

    public PlayZoneMediaManager getPlayZoneMediaManager() {
        return playZoneMediaManager;
    }

    public UnitExtraDataManager getUnitExtraDataManager() {
        return unitExtraDataManager;
    }

    public AssetsExtraDataManager getAssetsExtraDataManager() {
        return assetsExtraDataManager;
    }

    public AppVersionExtraDataManager getAppVersionExtraDataManager() {
        return appVersionExtraDataManager;
    }
}
