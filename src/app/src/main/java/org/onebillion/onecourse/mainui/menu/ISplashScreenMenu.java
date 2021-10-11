package org.onebillion.onecourse.mainui.menu;

public interface ISplashScreenMenu extends IMenu {
    /**
     * Make Presenter say proper instructions. This can have some animations too.
     * @param presenterName Indicates that which Presenter should interact with user
     *                      within this method.
     */
    void sayTouchTheBigButton(String presenterName);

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
