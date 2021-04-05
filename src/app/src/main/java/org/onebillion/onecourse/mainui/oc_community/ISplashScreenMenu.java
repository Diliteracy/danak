package org.onebillion.onecourse.mainui.oc_community;

public interface ISplashScreenMenu extends IMenu {
    /**
     * یک کال بک، برای کنترل کلیک بر روی دکمه ی بزرگ، ست میکند
     * @param action
     */
    void setOnClickListener(OnClickEvent action);

    /**
     * یک رفرنس از آبجکت ریموس منو به AppController برمیگرداند
     * @return
     */
    Remus getRemus();

    interface OnClickEvent {
        void onClick();
    }
}
