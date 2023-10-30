package org.danakapp.danak.feature.battery.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.battery.domain.model.BatteryStatus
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

    private val _isCharging = Channel<Boolean>()
    val isCharging = _isCharging.receiveAsFlow()

    /**
     * This BroadcastReceiver is responsible for receiving battery status updates from the system.
     * It updates the ViewModel's state and sends UI events to the fragment.
     */
    val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1

            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING

            if (level == -1)
                return

            viewModelScope.launch {
                when (val result = getBatteryStatus(level,isCharging)) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        when (result.data!!) {
                            BatteryStatus.CHARGING -> {
                               _isCharging.send(true)
                            }
                            BatteryStatus.VERY_LOW -> {
                                _uiEvents.send(UiEvents.BatteryLevelIsVeryLow)
                            }

                            BatteryStatus.LOW -> {

                            }

                            BatteryStatus.ENOUGH -> {
                                _uiEvents.send(UiEvents.BatteryChargedEnough)
                            }
                        }
                    }
                }
            }
        }
    }

    sealed class UiEvents {
        object BatteryLevelIsVeryLow : UiEvents()
        object BatteryChargedEnough : UiEvents()
        object BatteryCharging : UiEvents()
    }
}