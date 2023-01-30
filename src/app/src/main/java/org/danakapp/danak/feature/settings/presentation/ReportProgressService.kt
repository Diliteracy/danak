package org.danakapp.danak.feature.settings.presentation

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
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
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.settings.domain.usecase.ReportUsersProgress
import javax.inject.Inject

@AndroidEntryPoint
class ReportProgressService : Service() {
    @Inject
    lateinit var reportUsersProgress: ReportUsersProgress

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification =
            NotificationCompat.Builder(this, Constants.REPORT_NOTIFICATION_CHANNEL_ID)
                .setContentTitle(getString(R.string.sending_children_progress_report))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setOngoing(true)

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        reportUsersProgress(Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID))
            .onEach {
                when (it) {
                    is Resource.Error -> {
                        val updatedNotification = notification.setContentTitle(
                            it.message?.asString(this) ?: getString(R.string.error)
                        ).setOngoing(false)

                        notificationManager.notify(NOTIFICATION_ID, updatedNotification.build())

                        stopForeground(STOP_FOREGROUND_DETACH)
                        stopSelf()
                    }
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        val updatedNotification = notification.setContentTitle(
                            getString(R.string.children_progress_report_sent)
                        ).setOngoing(false)

                        notificationManager.notify(NOTIFICATION_ID, updatedNotification.build())

                        stopForeground(STOP_FOREGROUND_DETACH)
                        stopSelf()
                    }
                }
            }
            .launchIn(serviceScope)

        startForeground(NOTIFICATION_ID, notification.build())

        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val NOTIFICATION_ID = 1
    }
}