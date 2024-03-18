package org.danakapp.danak

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.yandex.metrica.YandexMetrica
import com.yandex.metrica.YandexMetricaConfig
import dagger.hilt.android.HiltAndroidApp
import io.tempo.Tempo
import io.tempo.timeSources.SlackSntpTimeSource
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.PlayZoneMediaManager
import java.io.File
import javax.inject.Inject

/**
 * The main application class for the Danak application.
 */
@HiltAndroidApp
class DanakApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        activateTempo()
        populateAssetProperties()
        createReportNotificationChannel()
        createAssetsInstallationNotificationChannel()
        createInAppUpdateNotificationChannel()
        activateAppMetrica()
    }


    /**
     * This function is used to get the configuration for the WorkManager.
     *
     * @return The WorkManager configuration.
     *
     */
    override fun getWorkManagerConfiguration() =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()


    /**
     * This function is used to create the notification channel for the report.
     *
     * Note: This function is only executed on devices running Android Oreo (API level 26) or above.
     *
     */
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

    /**

     * Creates a notification channel for assets installation.
     * This method should be called to create the notification channel
     * if the Android version is Oreo (API level 26) or higher.
     *
     * The channel has low importance, meaning that the notifications
     * will not interrupt the user and will be shown silently.
     *
     * @see Build.VERSION_CODES
     * @see NotificationChannel
     * @see NotificationManager
     */
    private fun createAssetsInstallationNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.ASSETS_INSTALLATION_NOTIFICATION_CHANNEL_ID,
                getString(R.string.assets_installation),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description =
                getString(R.string.assets_installation_notification_channel_description)

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Creates a notification channel for in app updates.
     *
     * Note: This function is only executed on devices running Android Oreo (API level 26) or above.
     *
     * The channel has low importance, meaning that the notifications
     * will not interrupt the user and will be shown silently.
     */
    private fun createInAppUpdateNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.IN_APP_UPDATE_NOTIFICATION_CHANNEL_ID,
                getString(R.string.in_app_update),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description =
                getString(R.string.assets_installation_notification_channel_description)

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * This function is used to activate the AppMetrica analytics library.
     */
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

    /**
     * This function is used to populate asset properties.
     */
    private fun populateAssetProperties() {
        AssetUtils.assetsRoot = File(filesDir, "assets").also { it.mkdirs() }
        AssetUtils.externalFilesDirectory = getExternalFilesDir(null)
        AssetUtils.cacheDirectory = cacheDir
        AssetUtils.playZoneVideoDirectory = getDir("pzvideo", MODE_PRIVATE)
        AssetUtils.playZoneMediaDirectory = getDir(PlayZoneMediaManager.MEDIA_FOLDER, MODE_PRIVATE)
        AssetUtils.contentResolver = contentResolver
        AssetUtils.standardTypeFace =
            Typeface.createFromAsset(assets, "onebillionreader-Regular.otf")
        AssetUtils.resources = resources
    }

    /**
     * This function is used to activate the Tempo time library.
     */
    private fun activateTempo() {
        Tempo.initialize(
            application = this,
            timeSources = listOf(SlackSntpTimeSource(ntpPool = "0.asia.pool.ntp.org"))
        )
    }
}