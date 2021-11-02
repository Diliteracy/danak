package org.onebillion.onecourse.mainui.menu;

import java.util.List;

public interface IGridMenu extends IMenu {
    /**
     * ابتدا starbar قبلی را حذف و سپس
     * به تعداد مشخص ستاره میسازد. چینش ستاره ها یک به یک و بر اساس موقعیت آنهاست.
     * پس در صورت گذاشتن break point اطراف و یا داخل این متد
     * باید انتظار مشکلاتی از قبیل ساخته نشدن تمامی ستاره ها را داشته باشید.
     * توجه کنید که این متد فقط ستاره ها را در جای مناسب میسازد و آن ها را نمایش نمیدهد.
     *
     * @param count تعداد ستاره هایی که میخوایم در starbar داشته باشید
     */
    void resetStarBar(int count);

    /**
     * از این متد برای نمایش تمامی ستاره ها استفاده کنید
     */
    void showStarBar();

    /**
     * این متد تمام ستاره ها را مخفی میکند.
     * توجه کنید که ستاره ها با این متد حذف نمیشوند و فقط مخفی میشوند.
     */
    void hideStarBar();

    /**
     * ستاره ها را به ترتیب از اول رنگ میکند.
     * به این شکل که ستاره اول اولین رنگ را میگیرد، ستاره دوم رنگ دوم را و ...
     *
     * @param colors ستاره ها به ترتیب به رنگ های داخل این لیست در می آیند. رنگ ها rgb و به این صورت است: 255,0,0
     */
    void setStarBarColors(List<Integer> colors);

    /**
     * جعبه ی بخش بازی ها را نمایش میدهد.
     * بخش بازی ها نیازی به ساخته شدن ندارد و فقط لازم است که در صورت نیاز نمایش اش دهید.
     */
    void showPlayZoneBox();

    /**
     * جعبه ی بخش بازی ها را مخفی میکند
     */
    void hidePlayZoneBox();

    /**
     * جعبه ی بخش بازی ها را فعال میکند
     */
    void enablePlayZoneBox();

    /**
     * جعبه ی بخش بازی ها را عیر فعال میکند
     */
    void disablePlayZoneBox();

    /**
     * با هر بار صدا کردن این متد جعبه ی بخش بازی ها یک بار تکان میخورد
     */
    void shakePlayZoneBox();

    /**
     * یک کال بک، برای کنترل کلیک بر روی جعبه ی بخش بازی ها، ست میکند
     *
     * @param action
     */
    void setPlayZoneBoxClickListener(OnPlayZoneBoxClickEvent action);

    /**
     * ابتدا rectbar فعلی را حذف و سپس
     * به تعداد مشخص مستطیل برای نمایش در بالای صفحه میسازد.
     * توجه کنید که این متد فقط مستطیل ها را در جای مناسب میسازد و آن ها را نمایش نمیدهد.
     *
     * @param count تعداد مستطیل های که میخواهید در بالای صفحه داشته باشید
     */
    void resetRectBar(int count);

    /**
     * مستطیل های بالای صفحه را نمایش میدهد
     */
    void showRectBar();

    /**
     * مستطیل های بالای صفحه را مخفی میکند.
     * توجه کنید که مستطیل ها با این متد حذف نمیشوند و فقط مخفی میشوند.
     */
    void hideRectBar();

    /**
     * مستطیل های بالای صفحه را به ترتیب از اول رنگ میکند.
     * به این شکل که مستطیل اول اولین رنگ را میگیرد، مستطیل دوم رنگ دوم را و ...
     *
     * @param colors
     */
    void setRectBarColors(List<Integer> colors);

    /**
     * مجموعه ای از انیمیشن ها و دستورات presenter ای است که با ترتیب مشخص اجرا میشوند.
     * مورد استفاده ی این متد برای وقتی است که برای اولین بار
     * و از طریق تمام شدن StudyMenu وارد GridMenu شده باشید.
     * این متد برای اجرا به element هایی از منو نیاز دارد که باید از قبل ساخته شده باشند.
     * سپس در زمان مناسب این element ها را نمایش میدهد.
     * * نکته مهم: برای نمایش انیمیشن جابه‌جایی ستاره ها از starbar به آیکن ها، حتما باید
     * تعداد ستاره ها با تعداد آیکن ها برابر باشد.
     *
     * @param newLevelReached
     * @param isPlayZoneActive
     * @param totalRectCount
     * @param rectBarColors
     */
    void movedToGridMenuForFirstTimeWithoutRemus(boolean newLevelReached,
                                                 boolean isPlayZoneActive,
                                                 int totalRectCount,
                                                 List<Integer> rectBarColors);

    /**
     * مجموعه ای از انیمیشن ها و دستورات presenter ای است که با ترتیب مشخص اجرا میشوند.
     * مورد استفاده ی این متد برای وقتی است که از بخش بازی ها به گرید منو برگشته باشید.
     */
    void returnedFromPlayZoneMenu();

    void backToGridMenu();

    /**
     * ابتدا گرید فعلی را حذف و سپس
     * گریدی از آیکن بر اساس اندازه ی صفحه دستگاه کاربر میسازد.
     * آیکن ها انذازه ی مشخصی دارند که با ("objectDict.get("icon_small میتوان این اندازه را پیدا کرد.
     * اول تعداد آیکن هایی که در یک سطر جا میشوند را پیدا میکند
     * سپس تعداد ستون ها را بر اساس تعداد آیکن های باقی مانده محاسبه میکند
     * و در آخر آیکن ها را به ترتیب در جای مناسب قرار میدهد.
     * دقت کنید که این متد آیکن ها را نمایش نمیدهد و فقط جای آن ها را مشخص میکند.
     *
     * @param iconPaths آدرس آیکن هایی که میخواهید در گرید داشته باشید. نام آیکن ها باید همراه با پسوند فایل باشد. مقدار null در لیست به معنی آیکن پیشفرض است.
     */
    void resetGrid(List<String> iconPaths);

    /**
     * تمام آیکن های گرید را نمایش میدهد
     */
    void showGrid();

    /**
     * تمام آیکن های گرید را مخفی میکند
     */
    void hideGrid();

    /**
     * به مدت مشخصی یک آیکن را تکان میدهد
     *
     * @param index    ایندکس آیکنی که میخواهید تکان دهید
     * @param duration مدت زمانی که میخوایذ آیکن را تکان دهید به میلی ثانیه
     */
    void shakeSmallIcon(int index, long duration);

    /**
     * ستاره ای از بالا سمت راست بر روی یک آیکن مشخص قرار میگیرد.
     *
     * @param smallIconIndex ایندکس آیکنی که میخواهید ستاره را بر روی آن قرار دهید
     * @param color          رنگ ستاره
     */
    void animateStarToSmallIcon(int smallIconIndex, int color);

    /**
     * یک کال بک، برای کنترل کلیک بر روی آیکن های گرید، ست میکند
     *
     * @param action
     */
    void setOnSmallIconClickListener(OnSmallIconClickEvent action);

    /**
     * دکمه گرید بعدی را نمایش میدهد
     */
    void showNextGridButton();

    /**
     * دکمه گرید بعدی را مخفی میکند
     */
    void hideNextGridButton();

    /**
     * دکمه گرید بعدی را فعال میکند
     */
    void enableNextGridButton();

    /**
     * دکمه گرید بعدی را غیر فعال میکند
     */
    void disableNextGridButton();

    /**
     * یک کال بک، برای کنترل کلیک بر روی دکمه گرید بعدی، ست میکند
     *
     * @param action
     */
    void setOnNextGridButtonClickListener(OnNextGridButtonClickEvent action);

    /**
     * دکمه گرید قبلی را نمایش میدهد
     */
    void showPreviousGridButton();

    /**
     * دکمه گرید قبلی را مخفی میکند
     */
    void hidePreviousGridButton();

    /**
     * دکمه گرید قبلی را فعال میکند
     */
    void enablePreviousGridButton();

    /**
     * دکمه گرید قبلی را غیر فعال میکند
     */
    void disablePreviousGridButton();

    /**
     * یک رفرنس از آبجکت SecretDialog منو به SessionController برمیگرداند
     *
     * @return
     */
    SecretDialog getSecretDialog();

    /**
     * یک کال بک، برای کنترل کلیک بر روی دکمه گرید بعدی، ست میکند
     *
     * @param action
     */
    void setOnPreviousGridButtonClickListener(OnPreviousGridButtonClickEvent action);


    /**
     * ستاره یونیت های کامل شده را در گرید منو رنگی می کند
     *
     * @param completedUnits یونیت های کامل شده
     */
    void colorStarsInGrid(List<Integer> completedUnits, List<Integer> starColors);

    /**
     * متن لیبل سمت راست پایین صفحه را تغییر میدهد
     *
     * @param text متنی که میخواهید در لیبل قرار دهید
     */
    void setBottomRightLabel(String text);

    interface OnPreviousGridButtonClickEvent {
        void onPreviousGridButtonClick();
    }

    interface OnNextGridButtonClickEvent {
        void onNextGridButtonClick();
    }

    interface OnSmallIconClickEvent {
        void onSmallIconClick(int index);
    }

    interface OnPlayZoneBoxClickEvent {
        void onPlayZoneBoxClick();
    }
}
