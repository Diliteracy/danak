package org.keepchildreninschool.core.cache;

import android.app.Activity;

public class PreferencesManager {
    private static PreferencesManager instance;
    private final PlayZoneMediaManager playZoneMediaManager;
    private final UnitExtraDataManager unitExtraDataManager;

    private PreferencesManager(Activity activity) {
        playZoneMediaManager = new PlayZoneMediaManager(activity);
        unitExtraDataManager = new UnitExtraDataManager(activity);
    }

    public static void createInstance(Activity activity) {
        instance = new PreferencesManager(activity);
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
}
