package org.danakapp.danak.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.danakapp.danak.MainActivity
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import java.util.Locale


fun getDeviceName(): String {
    val manufacturer = Build.MANUFACTURER
    val model = Build.MODEL
    return if (model.lowercase(Locale.getDefault())
            .startsWith(manufacturer.lowercase(Locale.getDefault()))
    ) {
        model.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    } else {
        manufacturer.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        } + " " + model
    }
}


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun showNotification(activity: MainActivity, title: String, content: String, description: String) {
    createNotificationChannel(activity, description)
    val builder = NotificationCompat.Builder(activity, Constants.REPORT_NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(title)
        .setContentText(content)
        .setPriority(NotificationCompat.PRIORITY_HIGH)

    with(NotificationManagerCompat.from(activity)) {
        notify(Constants.REPORT_NOTIFICATION_ID, builder.build())
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createNotificationChannel(activity: MainActivity, notificationDescription: String) {

    val notificationManager =
        activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val channel = NotificationChannel(
        Constants.REPORT_NOTIFICATION_CHANNEL_ID,
        "Important Notification Channel",
        NotificationManager.IMPORTANCE_HIGH,
    ).apply {
        description = notificationDescription
    }

    notificationManager.createNotificationChannel(channel)
}