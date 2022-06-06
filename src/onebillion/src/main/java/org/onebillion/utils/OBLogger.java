package org.onebillion.utils;

import android.util.Log;

public class OBLogger {
    public static String TAG = "onecourse";

    public static void log(String message) {
        if (message == null) return;
        Log.v(TAG, message);
    }

    public static void log(String format, Object... args) {
        try {
            log(String.format(format, args));
        } catch (Exception e) {
            log("Exception caught in log with format: %s", format);
            e.printStackTrace();
        }
    }
}
