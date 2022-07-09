package org.keepchildreninschool.core.cache;

import android.app.Activity;
import android.content.Context;

public class PreferencesManager {
    private static PreferencesManager instance;
    private final PlayZoneMediaManager playZoneMediaManager;
    private final UnitExtraDataManager unitExtraDataManager;

    private PreferencesManager(Context context) {
        playZoneMediaManager = new PlayZoneMediaManager(context);
        unitExtraDataManager = new UnitExtraDataManager(context);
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
}
