package org.onebillion.onecourse.mainui.oc_community;

public interface IMenu {
    /**
     * برای باز کردن یک منو از این متد استفاده میشود
     * هر منو ممکن است به روش خاصی باز شود
     */
    void open();

    /**
     * برای بستن یک منو از این متد استفاده میشود
     * هر منو ممکن است به روش خاصی بسته شود
     * @param success کال بکی که بعد از بسته شدن منو اجرا میشود
     */
    void close(Runnable success);
}
