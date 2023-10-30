package org.danakapp.danak.util

import android.content.Context
import android.os.Build
import android.provider.Settings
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

fun isTimeAutomatic(c: Context)=
     Settings.Global.getInt(c.contentResolver, Settings.Global.AUTO_TIME, 0) == 1

