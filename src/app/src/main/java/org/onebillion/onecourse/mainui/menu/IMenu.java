package org.onebillion.onecourse.mainui.menu;

public interface IMenu {
    /**
     * Open a menu.
     * @param buttonFlags ButtonFlags which will use with this menu.
     * @param parameters Parameters for opening this menu.
     */
    void open(int buttonFlags, String parameters);

    /**
     * Close a menu.
     * @param success A callback that will run when the menu closed successfully.
     */
    void close(Runnable success);
}
