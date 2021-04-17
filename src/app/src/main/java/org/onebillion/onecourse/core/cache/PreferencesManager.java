package org.onebillion.onecourse.core.cache;

import android.app.Activity;

public class PreferencesManager {
    private final PlayZoneMediaManager playZoneMediaManager;
    public PreferencesManager(Activity activity) {
        playZoneMediaManager = new PlayZoneMediaManager(activity);
    }

    public PlayZoneMediaManager getPlayZoneMediaManager() {
        return playZoneMediaManager;
    }
}
