package org.danakapp.danak.core.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import org.danakapp.danak.core.Constants

interface NightTimeManager {
    fun registerNightTimeManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        onNight: (() -> Unit)? = null,
        onDay: (() -> Unit)? = null
    )

    fun isNightTime(): Boolean

    companion object {
        var isEnable = true
    }
}

class LocalNightTimeManager : NightTimeManager, LifecycleEventObserver {
    private lateinit var context: Context
    private var onNight: (() -> Unit)? = null
    private var onDay: (() -> Unit)? = null

    private val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            if (!NightTimeManager.isEnable) {
                return
            }
            if (isNightTime()) {
                onNight?.let { it() }
            } else {
                onDay?.let { it() }
            }
        }
    }

    override fun registerNightTimeManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        onNight: (() -> Unit)?,
        onDay: (() -> Unit)?
    ) {
        this.context = context
        lifecycleOwner.lifecycle.addObserver(this)
        this.onNight = onNight
        this.onDay = onDay
    }

    override fun isNightTime() = DayHelper.isCurrentTimeBetweenDisallowHours(
        Constants.NIGHT_MODE_START_HOUR, Constants.NIGHT_MODE_END_HOUR
    )

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                context.registerReceiver(
                    timeReceiver,
                    IntentFilter(Intent.ACTION_TIME_TICK)
                )
            }

            Lifecycle.Event.ON_PAUSE -> {
                context.unregisterReceiver(timeReceiver)
            }

            else -> Unit
        }
    }
}
