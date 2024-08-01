package org.danakapp.danak.feature.asset_management.presentation

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.retry
import kotlinx.coroutines.flow.takeWhile
import org.danakapp.danak.MainActivity
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOnline
import org.danakapp.danak.util.throttleLatest

/**
 * Represents a worker class responsible for online asset installation.
 * This class is used to perform the installation of assets in an online environment.
 * It is constructed using dependency injection with the help of AssistedInject.
 *
 * @constructor Creates an instance of the OnlineAssetInstallationWorker class.
 *
 * @param context The context of the application.
 * @param parameters The parameters for the worker.
 * @param workManager The WorkManager instance for scheduling the worker.
 * @param installAssetsOnline The InstallAssetsOnline instance for installing online assets.
 *
 *
 * @throws Exception if there is an error during the installation process.
 */
@HiltWorker
class OnlineAssetInstallationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val workManager: WorkManager,
    private val installAssetsOnline: InstallAssetsOnline
) : CoroutineWorker(context, parameters) {
    private val progressNotification = NotificationCompat.Builder(
        applicationContext,
        Constants.ASSETS_INSTALLATION_NOTIFICATION_CHANNEL_ID
    )
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setOnlyAlertOnce(true)
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                applicationContext,
                0,
                Intent(
                    applicationContext,
                    MainActivity::class.java
                ),
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
            )
        )
        .addAction(
            NotificationCompat.Action(
                null,
                applicationContext.getString(R.string.stop),
                workManager.createCancelPendingIntent(id)
            )
        )

    /**
     * Represents a suspendable function that performs a specific work.
     * This function is executed when the worker is scheduled to run.
     *
     * @return The result of the work execution.
     *
     * @throws Exception if there is an error during the installation process.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun doWork(): Result {
        return try {
            var result: Result? = null
            val maxRetryCount = 10L
            val retryDelayMillis = 10000L
            installAssetsOnline()
                .takeWhile { !isStopped }
                .throttleLatest(1000)
                .mapLatest {
                    when (it) {
                        InstallAssetsOnline.State.Preparing -> {
                            notifyPreparingState()
                        }

                        is InstallAssetsOnline.State.Installing -> {
                            notifyInstallingState(it.installedAssetsSize, it.totalAssetsSize)
                        }

                        InstallAssetsOnline.State.Completed -> {
                            notifyCompletedState()

                            result = Result.success()
                        }

                        is InstallAssetsOnline.State.Failed -> {
                            notifyFailedState(it.throwable)

                            result = Result.retry()
                            delay(retryDelayMillis)
                            throw it.throwable
                        }
                    }
                }
                .retry(maxRetryCount)
                .flowOn(Dispatchers.Main)
                .collect()
            result ?: Result.failure()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    /**
     * Notifies the user that the online asset installation process is in the "Preparing" state.
     *
     * This method updates the progress notification to indicate that the installation process is in the "Preparing" state.
     *
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyPreparingState() {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOnline.State.Preparing::class.simpleName
            )
            .build()
        setProgress(data)

        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setContentTitle(applicationContext.getString(R.string.installing_assets))
                .setProgress(0, 0, true)
                .build()
        )
    }

    /**
     * Notifies the user that the online asset installation process is in the "Installing" state.
     *
     * This method updates the progress notification to indicate the installation progress and the size of the assets being installed.
     *
     * @param installedAssetsSize The size in bytes of the assets that have already been installed.
     * @param totalAssetsSize The total size in bytes of all assets being installed.
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyInstallingState(installedAssetsSize: Long, totalAssetsSize: Long) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOnline.State.Installing::class.simpleName
            )
            .putLong("totalAssetsSize", totalAssetsSize)
            .putLong("installedAssetsSize", installedAssetsSize)
            .build()
        setProgress(data)

        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setProgress(
                    100,
                    (installedAssetsSize * 100 / totalAssetsSize).toInt(),
                    false
                )
                .setContentTitle(applicationContext.getString(R.string.installing_assets))
                .setContentText(
                    applicationContext.getString(
                        R.string.installation_progress,
                        installedAssetsSize / 1024 / 1024,
                        totalAssetsSize / 1024 / 1024
                    )
                )
                .build()
        )
    }


    /**
     * Notifies the user that the online asset installation process has been completed.
     *
     * This method updates the progress notification to indicate that the installation process has been completed and sets the result notification to notify the user of the completion.
     *
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyCompletedState() {
        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setAutoCancel(true)
                .setOngoing(false)
                .setProgress(0, 0, false)
                .setContentTitle(
                    applicationContext.getString(R.string.finish_installation)
                )
                .setContentText(null)
                .build()
        )
    }

    /**
     * Notifies the user that the online asset installation process has failed.
     *
     * This method updates the progress notification to indicate that the installation process has failed and sets the result notification to notify the user of the failure.
     *
     * @param throwable the exception that caused the installation process to fail.
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyFailedState(throwable: Throwable) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOnline.State.Failed::class.simpleName
            )
            .putString("errorMessage", applicationContext.getString(R.string.error_network_failed))
            .build()
        setProgress(data)

        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setAutoCancel(true)
                .setOngoing(false)
                .setProgress(0, 0, false)
                .setContentTitle(
                    applicationContext.getString(R.string.error_install_assets)
                )
                .setContentText(null)
                .build()
        )
    }

    private suspend fun setForegroundNotification(notificationId: Int, notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            setForeground(
                ForegroundInfo(
                    notificationId,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            )
        } else {
            setForeground(
                ForegroundInfo(
                    notificationId,
                    notification
                )
            )
        }
    }
}