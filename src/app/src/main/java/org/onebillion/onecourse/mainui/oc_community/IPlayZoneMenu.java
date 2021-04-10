package org.onebillion.onecourse.mainui.oc_community;

import com.google.common.collect.Multimap;

import java.util.List;
import java.util.Map;

public interface IPlayZoneMenu extends IMenu {
    /**
     * انیمیشن ورود به بخش بازی ها. به همراه چند دستور پرزنتر
     */
    void intro();

    /**
     * به تعدادی مشخص دکمه دایره شکل میسازد
     * @param iconPaths آدرس آیکن هایی که میخواهید برای آن ها دکمه داشته باشید. نام آیکن ها باید همراه با پسوند فایل باشد. مقدار null در لیست به معنی آیکن پیشفرض است.
     */
    void createCircleButtons(List<String> iconPaths);

    /**
     * یک کال بک، برای کنترل کلیک بر روی دکمه های دایره شکل، ست میکند
     * @param action
     */
    void setOnCircleButtonClickEventListener(OnCircleButtonClickEvent action);

    /**
     * یک مدیا بخش بازی ها (مثل نقاشی یا فیلم) را با انیمیشنی بر روی نوار پایین صفحه میگذارد
     * @param thumbnailFileName نام فایل تصویر کوچک
     * @param borderColor رنگ کناره ی تصویر کوچک
     */
    void animateMediaThumbnailOn(String thumbnailFileName, int borderColor);

    /**
     * مدیا هایی را در نوار پایین صفحه قرار میدهد. این متد اینیمیشن ندارد
     * @param thumbnails مپی از نام فایل تصویر کوچک و رنگ کناره ی هر تصویر کوچک
     */
    void loadMediaThumbnails(Multimap<String, Integer> thumbnails);

    /**
     * مدیای یک تصویر کوچک را پخش میکند. از آنجایی که مدیا های مختلفی وجود دارد پخش آن ها متفاوت است.
     * این متد تمام انواع مدیا ها را پخش میکند.
     * @param typeId نوع مدیا
     * @param parameters پارامتر های مدیا
     * @param thumbnailIndex ایندکس تصویر کوچک مدیایی که قرار است پلی شود
     */
    void playMedia(int typeId, Map<String, String> parameters, int thumbnailIndex);

    /**
     * یک کال بک، برای کنترل کلیک بر روی تصاویر کوچک مدیا ها، ست میکند
     * @param action
     */
    void setOnMediaThumbnailClickEventListener(OnMediaThumbnailClickEvent action);

    /**
     *تصویر کوچک مدیایی را حذف میکند.
     * @param thumbnailIndex ایندکس تصویر کوچک مدیایی که قرار است پاک شود
     */
    void deleteMediaThumbnail(int thumbnailIndex);

    /**
     * یک کال بک، برای کنترل پاک کردن مدیا ها، ست میکند
     * @param action
     */
    void setOnMediaDeleteButtonClickEventListener(OnMediaDeleteButtonClickEvent action);

    interface OnCircleButtonClickEvent {
        void onCircleButtonClick();
    }

    interface OnMediaThumbnailClickEvent {
        void onMediaThumbnailClick();
    }

    interface OnMediaDeleteButtonClickEvent {
        void onMediaReadyToDelete();
    }
}
