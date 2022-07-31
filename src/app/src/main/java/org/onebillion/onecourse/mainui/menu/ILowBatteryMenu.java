package org.onebillion.onecourse.mainui.menu;

import org.onebillion.onecourse.IMenu;

public interface ILowBatteryMenu extends IMenu {
    void showChargingCable();

    void showChargingCableWithPresenter();
}
