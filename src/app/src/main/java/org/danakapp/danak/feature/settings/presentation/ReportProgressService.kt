package org.danakapp.danak.feature.settings.presentation

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.settings.domain.usecase.ReportUsersProgress
import javax.inject.Inject

/**
 * This class represents a service for reporting progress.
 *
 * It extends the Android [Service] class and is annotated with [@AndroidEntryPoint] for dependency injection.
 */
@AndroidEntryPoint
class ReportProgressService : Service() {
    @Inject
    lateinit var reportUsersProgress: ReportUsersProgress

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * This method is called when a client binds to the service.
     *
     * It returns an [IBinder] interface that the client can use to interact with the service.
     *
     * @param intent The intent used to bind to the service.
     * @return An [IBinder] interface that the client can use to interact with the service.
     */
    override fun onBind(p0: Intent?): IBinder? {
        return null
    }


    /**
     * This method is called when the service is started.
     *
     * It creates a notification, reports the progress of users, and updates the notification accordingly.
     *
     * @param intent The intent used to start the service.
     * @param flags Additional flags indicating how the service should be started.
     * @param startId A unique integer representing the start request.
     * @return The service's start mode, either [Service.START_STICKY], [Service.START_NOT_STICKY], or [Service.START_REDELIVER_INTENT].
     */
    @SuppressLint("HardwareIds")
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification =
            NotificationCompat.Builder(this, Constants.REPORT_NOTIFICATION_CHANNEL_ID)
                .setContentTitle(getString(R.string.sending_children_progress_report))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setOngoing(true)

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        reportUsersProgress(
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: "Undefined"
        )
            .onEach {
                when (it) {
                    is ReportUsersProgress.State.Failed -> {
                        val updatedNotification = notification.setContentTitle(
                            it.throwable.localizedMessage ?: getString(R.string.error)
                        ).setOngoing(false)

                        notificationManager.notify(
                            Constants.REPORT_NOTIFICATION_ID,
                            updatedNotification.build()
                        )

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            stopForeground(STOP_FOREGROUND_DETACH)
                        } else {
                            stopForeground(false)
                        }
                        stopSelf()
                    }

                    ReportUsersProgress.State.Succeed -> {
                        val updatedNotification = notification.setContentTitle(
                            getString(R.string.children_progress_report_sent)
                        ).setOngoing(false)

                        notificationManager.notify(
                            Constants.REPORT_NOTIFICATION_ID,
                            updatedNotification.build()
                        )

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            stopForeground(STOP_FOREGROUND_DETACH)
                        } else {
                            stopForeground(false)
                        }
                        stopSelf()
                    }
                }
            }
            .launchIn(serviceScope)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(Constants.REPORT_NOTIFICATION_ID, notification.build())
        } else {
            startForeground(
                Constants.REPORT_NOTIFICATION_ID,
                notification.build(),
                FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        }

        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}