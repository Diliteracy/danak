package org.onebillion.onecourse.mainui.menu;

public interface ISplashScreenMenu extends IMenu {
    /**
     * یک کال بک، برای کنترل کلیک بر روی دکمه ی بزرگ، ست میکند
     * @param action
     */
    void setOnClickListener(OnClickEvent action);

    /**
     * یک رفرنس از آبجکت SecretDialog منو به SessionController برمیگرداند
     * @return
     */
    SecretDialog getSecretDialog();

    interface OnClickEvent {
        void onClick();
    }
}
