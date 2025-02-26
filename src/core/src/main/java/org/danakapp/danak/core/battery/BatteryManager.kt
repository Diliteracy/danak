package org.danakapp.danak.core.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.danakapp.danak.core.Constants

interface BatteryManager {
    fun registerBatteryManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        onChargedEnough: (() -> Unit)? = null,
        onVeryLowLevel: (() -> Unit)? = null
    )

    fun getChargingStatus(): StateFlow<Boolean>
}

class LocalBatteryManager : BatteryManager, LifecycleEventObserver {
    private lateinit var context: Context
    private var chargingStatus = MutableStateFlow(false)
    private var onChargedEnough: (() -> Unit)? = null
    private var onVeryLowLevel: (() -> Unit)? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1

            val status = intent?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING

            chargingStatus.update { isCharging }

            if (level == -1)
                return

            if (level <= Constants.LOW_BATTERY_LEVEL) {
                onVeryLowLevel?.let { it() }
            } else if (level >= Constants.ENOUGH_BATTERY_LEVEL) {
                onChargedEnough?.let { it() }
            }
        }
    }

    override fun registerBatteryManager(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        onChargedEnough: (() -> Unit)?,
        onVeryLowLevel: (() -> Unit)?
    ) {
        this.context = context
        lifecycleOwner.lifecycle.addObserver(this)
        this.onChargedEnough = onChargedEnough
        this.onVeryLowLevel = onVeryLowLevel
    }

    override fun getChargingStatus() = chargingStatus.asStateFlow()

    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                context.registerReceiver(
                    batteryReceiver,
                    IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                )
            }

            Lifecycle.Event.ON_PAUSE -> {
                context.unregisterReceiver(batteryReceiver)
            }

            else -> Unit
        }
    }
}