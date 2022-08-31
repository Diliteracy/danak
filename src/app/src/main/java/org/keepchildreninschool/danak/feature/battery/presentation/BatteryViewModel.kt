package org.keepchildreninschool.danak.feature.battery.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.feature.battery.domain.model.BatteryStatus
import org.keepchildreninschool.danak.feature.battery.domain.usecase.GetBatteryStatus
import javax.inject.Inject

@HiltViewModel
class BatteryViewModel @Inject constructor(
    private val getBatteryStatus: GetBatteryStatus
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            if (level == -1)
                return

            viewModelScope.launch {
                when (val result = getBatteryStatus(level)) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        when (result.data!!) {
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
    }
}