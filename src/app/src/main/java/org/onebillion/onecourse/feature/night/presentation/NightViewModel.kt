package org.onebillion.onecourse.feature.night.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.core.Resource
import org.onebillion.onecourse.feature.night.domain.usecase.IsCurrentTimeInNightHours
import javax.inject.Inject

@HiltViewModel
class NightViewModel @Inject constructor(
    private val isCurrentTimeInNightHours: IsCurrentTimeInNightHours
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _isNightModeEnable = MutableStateFlow(true)

    val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(p0: Context?, p1: Intent?) {
            if (!_isNightModeEnable.value)
                return
            viewModelScope.launch {
                when (val result = isCurrentTimeInNightHours()) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        if (result.data!!)
                            _uiEvents.send(UiEvents.ItIsNightTime)
                        else
                            _uiEvents.send(UiEvents.ItIsDayTime)
                    }
                }
            }
        }
    }

    fun disableNightMode() {
        _isNightModeEnable.value = false
    }

    fun isNightModeEnable(): Boolean {
        return _isNightModeEnable.value
    }

    fun isNightTime(): Boolean {
        if (!isNightModeEnable())
            return false

        var result = false
        when (val resource = isCurrentTimeInNightHours()) {
            is Resource.Error -> {}
            is Resource.Loading -> {}
            is Resource.Success -> {
                result = resource.data!!
            }
        }
        return result
    }

    sealed class UiEvents {
        object ItIsNightTime : UiEvents()
        object ItIsDayTime : UiEvents()
    }
}