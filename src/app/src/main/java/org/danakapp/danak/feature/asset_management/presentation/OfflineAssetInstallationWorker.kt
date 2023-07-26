package org.danakapp.danak.feature.asset_management.presentation

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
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
     * This method performs the asset installation work.
     *
     * @return The result of the asset installation work.
     *
     * @throws Exception if there is an error during asset installation.
     */
    override suspend fun doWork(): Result {
        return try {
            // cancel result notification from previous attempts
            notificationManager.cancel(Constants.ASSETS_INSTALLATION_RESULT_NOTIFICATION_ID)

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
     *
     * @return Nothing
     *
     * @throws Exception if there is an error during the notification process.
     */
    private suspend fun notifyPreparingState() {
        val data = Data.Builder()
            .putString(
                "state",
                InstallAssetsOffline.State.Preparing::class.simpleName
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
     * This method is responsible for notifying the user that the asset installation process is in the installing state and the progress percentage.
     *
     * @param progressPercentage The percentage of the installation progress.
     *
     * @return Nothing
     *
     * @throws Exception if there is an error during the notification process.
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

        setForeground(
            ForegroundInfo(
                Constants.ASSETS_INSTALLATION_PROGRESS_NOTIFICATION_ID,
                progressNotification
                    .setProgress(
                        100,
                        progressPercentage.toInt(),
                        false
                    )
                    .build()
            )
        )
    }


    /**
     * This method is responsible for notifying the user that the asset installation process has been completed.
     *
     * @return Nothing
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