package org.onebillion.onecourse.savadd.clean.application;

import org.onebillion.onecourse.savadd.KCIS_ConfigManager;

public class AppPlayZoneController {
    private int playzoneActiveHour;

    public void initialize() {
        playzoneActiveHour = KCIS_ConfigManager.getInstance().getFatControllerPlayzoneActiveHour();
    }
}
