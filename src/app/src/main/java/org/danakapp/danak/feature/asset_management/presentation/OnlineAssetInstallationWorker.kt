package org.danakapp.danak.feature.asset_management.presentation

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import org.danakapp.danak.MainActivity
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOnline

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
    private val notificationManager =
        applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private val progressNotification = NotificationCompat.Builder(
        applicationContext,
        Constants.ASSETS_INSTALLATION_NOTIFICATION_CHANNEL_ID
    )
        .setContentTitle(applicationContext.getString(R.string.installing_assets))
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

    private val resultNotification = NotificationCompat.Builder(
        applicationContext,
        Constants.ASSETS_INSTALLATION_NOTIFICATION_CHANNEL_ID
    )
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setOnlyAlertOnce(true)
        .setOngoing(false)
        .setAutoCancel(true)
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

    /**
     * Represents a suspendable function that performs a specific work.
     * This function is executed when the worker is scheduled to run.
     *
     * @return The result of the work execution.
     *
     * @throws Exception if there is an error during the installation process.
     */
    override suspend fun doWork(): Result {
        return try {
            // cancel result notification from previous attempts
            notificationManager.cancel(Constants.ASSETS_INSTALLATION_RESULT_NOTIFICATION_ID)

            var result: Result? = null
            val maxRetryCount = 10L
            val retryDelayMillis = 10000L
            installAssetsOnline()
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

        setForeground(
            ForegroundInfo(
                Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
                progressNotification
                    .setProgress(0, 0, true)
                    .build()
            )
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

        setForeground(
            ForegroundInfo(
                Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
                progressNotification
                    .setProgress(
                        100,
                        (installedAssetsSize * 100 / totalAssetsSize).toInt(),
                        false
                    )
                    .setContentText(
                        applicationContext.getString(
                            R.string.installation_progress,
                            installedAssetsSize / 1024 / 1024,
                            totalAssetsSize / 1024 / 1024
                        )
                    )
                    .build()
            )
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
        notificationManager.notify(
            Constants.ASSETS_INSTALLATION_RESULT_NOTIFICATION_ID,
            resultNotification
                .setContentTitle(
                    applicationContext.getString(R.string.finish_installation)
                )
                .build()
        )
        setForeground(
            ForegroundInfo(
                Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
                progressNotification
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setProgress(0, 0, false)
                    .setContentTitle(
                        applicationContext.getString(R.string.finish_installation)
                    )
                    .build()
            )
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
            .putString("errorMessage", throwable.localizedMessage)
            .build()
        setProgress(data)

        notificationManager.notify(
            Constants.ASSETS_INSTALLATION_RESULT_NOTIFICATION_ID,
            resultNotification
                .setContentTitle(
                    applicationContext.getString(R.string.error_install_assets)
                )
                .build()
        )
        setForeground(
            ForegroundInfo(
                Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
                progressNotification
                    .setAutoCancel(true)
                    .setOngoing(false)
                    .setProgress(0, 0, false)
                    .setContentTitle(
                        applicationContext.getString(R.string.error_install_assets)
                    )
                    .build()
            )
        )
    }
}