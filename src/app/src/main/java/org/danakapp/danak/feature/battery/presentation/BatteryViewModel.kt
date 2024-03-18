package org.danakapp.danak.feature.battery.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.danakapp.danak.feature.battery.domain.usecase.GetBatteryStatus
import javax.inject.Inject

/**
 * This class represents the ViewModel for the Battery Fragment of the application.
 * It is responsible for handling the battery status of the device and sending UI events to the fragment.
 *
 */
@HiltViewModel
class BatteryViewModel @Inject constructor(
    private val getBatteryStatus: GetBatteryStatus
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging = _isCharging.asStateFlow()

    /**
     * This BroadcastReceiver is responsible for receiving battery status updates from the system.
     * It updates the ViewModel's state and sends UI events to the fragment.
     */
    val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
            _isCharging.update { isCharging }

            if (level == -1)
                return

            viewModelScope.launch {
                when (getBatteryStatus(level)) {
                    GetBatteryStatus.State.Enough -> {
                        _uiEvents.send(UiEvents.BatteryChargedEnough)
                    }

                    GetBatteryStatus.State.VeryLow -> {
                        _uiEvents.send(UiEvents.BatteryLevelIsVeryLow)
                    }

                    GetBatteryStatus.State.Low -> {}
                    is GetBatteryStatus.State.Failed -> {}
                }
            }
        }
    }

    sealed class UiEvents {
        object BatteryChargedEnough : UiEvents()
        object BatteryLevelIsVeryLow : UiEvents()
    }
}