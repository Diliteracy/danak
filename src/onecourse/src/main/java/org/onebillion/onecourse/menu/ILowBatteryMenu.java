package org.onebillion.onecourse.menu;

public interface ILowBatteryMenu extends IMenu {
    void showChargingAnimation();

    void presenterAskForCharging();
}
