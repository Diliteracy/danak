package org.danakapp.danak

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.RequiresApi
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
 * This base application is needed for using hilt in tests
 * because hilt in tests cannot work with an `Application` annotated with `@HiltAndroidApp`
 *
 * **See Also:** [@CustomTestApplication value cannot be annotated with @HiltAndroidApp](https://github.com/google/dagger/issues/2033)
 */
open class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        activateTempo()
        populateAssetProperties()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createReportNotificationChannel()
            createAssetsInstallationNotificationChannel()
            createInAppUpdateNotificationChannel()
        }
        activateAppMetrica()
    }

    /**
     * Creates a notification channel for progress report.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createReportNotificationChannel() {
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

    /**
     * Creates a notification channel for assets installation.
     *
     * The channel has low importance, meaning that the notifications
     * will not interrupt the user and will be shown silently.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createAssetsInstallationNotificationChannel() {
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

    /**
     * Creates a notification channel for in app updates.
     *
     * The channel has low importance, meaning that the notifications
     * will not interrupt the user and will be shown silently.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    private fun createInAppUpdateNotificationChannel() {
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
     * Populates asset properties.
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
     * Activates the Tempo time library.
     */
    private fun activateTempo() {
        Tempo.initialize(
            application = this,
            timeSources = listOf(SlackSntpTimeSource(ntpPool = "0.asia.pool.ntp.org"))
        )
    }
}

/**
 * The main application class for the Danak application.
 */
@HiltAndroidApp
class DanakApplication : BaseApplication(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    /**
     * Sets up the configuration for the WorkManager.
     *
     * @return The WorkManager configuration.
     */
    override fun getWorkManagerConfiguration() =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}