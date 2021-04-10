package org.onebillion.onecourse.mainui.oc_community;

import java.util.List;

public interface ILibraryMenu extends IMenu {
    /**
     * آیکن کتاب ها را در طبقات کتابخانه میچیند
     * این متد آیکن ها را به طور مساوی تقسیم میکند و در سه طبقه میچنید
     * @param iconPaths لیست آیکن کتاب ها
     */
    void createBookIcons(List<String> iconPaths);

    /**
     * یک کال بک، برای کنترل کلیک بر روی آیکن کتاب ها، ست میکند
     * @param action
     */
    void setOnBookIconClickEventListener(OnBookIconClickEvent action);

    interface OnBookIconClickEvent {
        void onBookIconClick();
    }
}
