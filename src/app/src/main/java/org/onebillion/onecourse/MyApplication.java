package org.onebillion.onecourse;

import android.app.Application;

import com.yandex.metrica.YandexMetrica;
import com.yandex.metrica.YandexMetricaConfig;

import dagger.hilt.android.HiltAndroidApp;


@HiltAndroidApp
public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        activateAppMetrica();

    }

    private void activateAppMetrica() {
        YandexMetricaConfig appMetricaConfig = YandexMetricaConfig.newConfigBuilder("268e8168-12fb-45c7-910e-e339f40c4390")
                .withLocationTracking(true)
                .withStatisticsSending(true)
                .withSessionTimeout(15)
                .withLogs()
                .build();
        YandexMetrica.activate(getApplicationContext(), appMetricaConfig);
    }
}
