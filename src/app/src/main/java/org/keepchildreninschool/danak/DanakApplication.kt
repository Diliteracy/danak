package org.keepchildreninschool.danak

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import com.yandex.metrica.YandexMetricaConfig
import com.yandex.metrica.YandexMetrica

@HiltAndroidApp
class DanakApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        activateAppMetrica()
    }

    private fun activateAppMetrica() {
        val appMetricaConfig =
            YandexMetricaConfig.newConfigBuilder(BuildConfig.APPMETRICA_API_KEY)
                .withLocationTracking(true)
                .withStatisticsSending(true)
                .withSessionTimeout(15)
                .withLogs()
                .build()
        YandexMetrica.activate(applicationContext, appMetricaConfig)
    }
}