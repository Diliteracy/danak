package org.onebillion.onecourse;

import android.app.Application;
import android.content.Context;
import com.yandex.metrica.YandexMetrica;
import com.yandex.metrica.YandexMetricaConfig;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        //Initialize the AppMetrica library in the app
        YandexMetricaConfig config = YandexMetricaConfig.newConfigBuilder("9076f262-4048-4e99-93e3-7e665205ecaa")
                .withNativeCrashReporting(false)
                .withLocationTracking(false)
                .withAppVersion(BuildConfig.VERSION_NAME)
                .build();
        YandexMetrica.activate(getApplicationContext(), config);
        YandexMetrica.enableActivityAutoTracking(this);
    }
}
