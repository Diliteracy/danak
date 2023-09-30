package org.danakapp.danak.util

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.view.MotionEvent
import android.view.View
import androidx.annotation.RequiresApi

fun View.setOnLongClickListener(longClickDuration: Long, listener: () -> Unit) {
    setOnTouchListener(object : View.OnTouchListener {
        private val handler = Handler()

        override fun onTouch(v: View?, event: MotionEvent?): Boolean {
            if (event?.action == MotionEvent.ACTION_DOWN) {
                handler.postDelayed({ listener.invoke() }, longClickDuration)
            } else if (event?.action == MotionEvent.ACTION_UP) {
                handler.removeCallbacksAndMessages(null)
            }
            return true
        }
    })
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
fun Activity.hasNotificationPermissionGranted(): Boolean {
    var allPermissionProvided = true

    val requiredPermissions = listOf(
        Manifest.permission.POST_NOTIFICATIONS
    )

    for (perm in requiredPermissions) {

        val checkVal = checkCallingOrSelfPermission(perm)

        if (checkVal != PackageManager.PERMISSION_GRANTED) {
            allPermissionProvided = false
            break;
        }
    }
    return allPermissionProvided
}