package org.onebillion.onecourse.mainui.menu;

import org.onebillion.onecourse.IMenu;

public interface ISplashScreenMenu extends IMenu {
    /**
     * Make Presenter say proper instructions. This can have some animations too.
     */
    void sayTouchTheBigButton();

    /**
     * Register a callback to be invoked when the "Big Button" is clicked.
     * @param action The callback that will run
     */
    void setOnClickListener(OnClickEvent action);

    SecretDialog getSecretDialog();

    interface OnClickEvent {
        void onClick();
    }
}
