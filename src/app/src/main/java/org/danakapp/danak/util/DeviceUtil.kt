package org.danakapp.danak.util

import android.os.Build

object Device {
    val model: String? = Build.MODEL
    val manufacturer: String? = Build.MANUFACTURER
}