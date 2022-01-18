package org.onebillion.onecourse.mainui.menu;

public interface ILowBatteryMenu extends IMenu {


    // TODO rewrite this method
    /**
     * Refresh the ui according to device's battery status.
    // * @param isFirstTime Indicates if it is the first time that this menu
     *                    is going to show or not.
     */
    /* void refresh(boolean isFirstTime);*/

    void demo_battery(Boolean isCharging);

    void demo_presenter_battery();
}
