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
import org.danakapp.danak.MainActivity
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOffline


/**
 * Represents a worker class responsible for offline asset installation.
 * This class is used to perform the installation of assets in the background.
 * It is constructed using dependency injection with the help of AssistedInject.
 *
 * @param context The context in which the worker is running.
 * @param parameters The parameters for the worker.
 * @param workManager The WorkManager instance to manage the worker.
 * @param installAssetsOffline The InstallAssetsOffline instance to install assets offline.
 *
 * @throws Exception if there is an error during asset installation.
 */
@HiltWorker
class OfflineAssetInstallationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val workManager: WorkManager,
    private val installAssetsOffline: InstallAssetsOffline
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
     * This method performs the asset installation work.
     *
     * @return The result of the asset installation work.
     *
     * @throws Exception if there is an error during asset installation.
     */
    override suspend fun doWork(): Result {
        return try {
            var result: Result? = null
            installAssetsOffline().collect {
                when (it) {
                    InstallAssetsOffline.State.Preparing -> {
                        notifyPreparingState()
                    }
                    is InstallAssetsOffline.State.Installing -> {
                        notifyInstallingState(it.progressPercentage)
                    }
                    InstallAssetsOffline.State.Completed -> {
                        notifyCompletedState()

                        result = Result.success()
                        return@collect
                    }
                    is InstallAssetsOffline.State.Failed -> {
                        notifyFailedState(it.throwable)

                        result = Result.failure()
                        return@collect
                    }
                }
            }
            result ?: Result.failure()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    /**
     * This method is responsible for notifying the user that the asset installation process is in the preparing state.
     */
    private suspend fun notifyPreparingState() {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Preparing::class.simpleName
            )
            .build()
        setProgress(data)

        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setProgress(0, 0, true)
                .setContentTitle(applicationContext.getString(R.string.installing_assets))
                .build()
        )
    }

    /**
     * This method is responsible for notifying the user that the asset installation process is in the installing state and the progress percentage.
     *
     * @param progressPercentage The percentage of the installation progress.
     */
    private suspend fun notifyInstallingState(progressPercentage: Float) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Installing::class.simpleName
            )
            .putFloat("progressPercentage", progressPercentage)
            .build()
        setProgress(data)

        setForegroundNotification(
            notificationId = Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
            notification = progressNotification
                .setProgress(
                    100,
                    progressPercentage.toInt(),
                    false
                )
                .setContentTitle(applicationContext.getString(R.string.installing_assets))
                .build()
        )
    }


    /**
     * This method is responsible for notifying the user that the asset installation process has been completed.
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
     * This method is responsible for notifying the user that the asset installation process has failed.
     *
     * @param throwable The Throwable object containing the error message.
     *
     * @return Nothing
     *
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyFailedState(throwable: Throwable) {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Failed::class.simpleName
            )
            .putString("errorMessage", throwable.localizedMessage)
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