package org.danakapp.danak.feature.startup.presentation

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.MainActivity
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.startup.domain.usecase.GetLastAvailableAppVersion

/**
 * This class represents a worker for performing in-app updates.
 *
 * @param context The context of the worker.
 * @param parameters The parameters for the worker.
 * @param getLastAvailableAppVersion The use case for retrieving the last available app version.
 */
@HiltWorker
class InAppUpdateWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val getLastAvailableAppVersion: GetLastAvailableAppVersion
) : CoroutineWorker(context, parameters) {

    /**
     * Performs the actual work of the worker.
     *
     * This method is called by the WorkManager to execute the worker's task.
     * It calls the [getLastAvailableAppVersion] use case to retrieve the last available app version.
     *
     * @return The result of the worker's execution.
     *         Returns [Result.success] if the last available app version retrieval is successful.
     *         Returns [Result.retry] if an error occurs during the retrieval.
     * @see CoroutineWorker
     * @see GetLastAvailableAppVersion
     * @see Result
     */
    override suspend fun doWork(): Result {
        return when (val result = getLastAvailableAppVersion()) {
            is GetLastAvailableAppVersion.State.Success -> {
                val currentVersionCode = BuildConfig.VERSION_CODE
                if (currentVersionCode < result.lastAvailableAppVersionCode) {
                    val notificationManager =
                        applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    val notification = NotificationCompat.Builder(
                        applicationContext,
                        Constants.IN_APP_UPDATE_NOTIFICATION_CHANNEL_ID
                    )
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setOnlyAlertOnce(true)
                        .setOngoing(false)
                        .setAutoCancel(true)
                        .setContentTitle(applicationContext.getString(R.string.new_version_available))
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
                    notificationManager.notify(
                        Constants.IN_APP_UPDATE_NOTIFICATION_ID,
                        notification.build()
                    )
                }
                Result.success()
            }

            is GetLastAvailableAppVersion.State.Error -> {
                Result.retry()
            }
        }
    }
}