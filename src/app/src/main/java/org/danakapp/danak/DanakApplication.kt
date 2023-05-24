package org.danakapp.danak

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.yandex.metrica.YandexMetrica
import com.yandex.metrica.YandexMetricaConfig
import dagger.hilt.android.HiltAndroidApp
import org.danakapp.danak.core.Constants
import javax.inject.Inject

@HiltAndroidApp
class DanakApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createReportNotificationChannel()
        createAssetsInstallationNotificationChannel()
        activateAppMetrica()
    }

    override fun getWorkManagerConfiguration() =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createReportNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.REPORT_NOTIFICATION_CHANNEL_ID,
                getString(R.string.report_children_progress),
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = getString(R.string.report_notification_channel_description)

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createAssetsInstallationNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.ASSETS_INSTALLATION_NOTIFICATION_CHANNEL_ID,
                getString(R.string.assets_installation),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = getString(R.string.assets_installation_notification_channel_description)

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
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