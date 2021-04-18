package org.onebillion.onecourse.core.cache;

import android.app.Activity;

public class PreferencesManager {
    private final PlayZoneMediaManager playZoneMediaManager;
    private final UnitExtraDataManager unitExtraDataManager;

    public PreferencesManager(Activity activity) {
        playZoneMediaManager = new PlayZoneMediaManager(activity);
        unitExtraDataManager = new UnitExtraDataManager(activity);
    }

    public PlayZoneMediaManager getPlayZoneMediaManager() {
        return playZoneMediaManager;
    }

    public UnitExtraDataManager getUnitExtraDataManager() {
        return unitExtraDataManager;
    }
}
