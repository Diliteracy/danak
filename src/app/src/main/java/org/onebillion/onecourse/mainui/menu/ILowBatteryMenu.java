package org.onebillion.onecourse.mainui.menu;

public interface ILowBatteryMenu extends IMenu {

    // TODO rewrite this method
    /**
     * Refresh the ui according to device's battery status.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     * @param isFirstTime Indicates if it is the first time that this menu
     *                    is going to show or not.
     */
    void refresh(String presenterName, boolean isFirstTime);
}
