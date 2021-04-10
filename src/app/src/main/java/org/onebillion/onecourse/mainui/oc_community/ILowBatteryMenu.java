package org.onebillion.onecourse.mainui.oc_community;

public interface ILowBatteryMenu extends IMenu {
    /**
     * با تغییر وضعیت باتری این متد اجرا میشود
     * که در آن بر اساس وضعیت جدید باتری تصمیم گرفته میشود که منو
     * چه چیزی نمایش دهد.
     */
    void refresh();
}
