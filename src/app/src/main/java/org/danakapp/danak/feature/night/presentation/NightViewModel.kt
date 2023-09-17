package org.danakapp.danak.feature.night.presentation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.night.domain.usecase.IsCurrentTimeInNightHours
import javax.inject.Inject

/**
 * This class represents a ViewModel for handling night-related functionality.
 *
 * It is annotated with [@HiltViewModel] for dependency injection.
 *
 * The ViewModel is responsible for managing the business logic and state related to night functionality.
 *
 * @see ViewModel
 * @see HiltViewModel
 */
@HiltViewModel
class NightViewModel @Inject constructor(
    private val isCurrentTimeInNightHours: IsCurrentTimeInNightHours
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _isNightModeEnable = MutableStateFlow(true)

    /**
     * A BroadcastReceiver that receives time updates and determines if it is currently night time.
     *
     * This class extends the BroadcastReceiver class and overrides the  onReceive  method to handle time updates.
     * It checks if the night mode is enabled and then calls the  isCurrentTimeInNightHours  method to determine if it is currently night time.
     * Based on the result, it sends the corresponding UI event using the  _uiEvents  LiveData.
     */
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

    /**
     * Disables the night mode.
     *
     * This method sets the value of the  _isNightModeEnable  LiveData to  false , indicating that the night mode is disabled.
     */
    fun disableNightMode() {
        _isNightModeEnable.value = false
    }

    /**
     * Checks if the night mode is enabled.
     *
     * This method retrieves the value of the  _isNightModeEnable  LiveData and returns it.
     *
     * @return  true  if the night mode is enabled,  false  otherwise.
     */
    fun isNightModeEnable(): Boolean {
        return _isNightModeEnable.value
    }

    /**
     * Checks if it is currently night time.
     *
     * This method checks if the night mode is enabled and then determines if the current time is within the night hours.
     *
     * @return  true  if it is currently night time,  false  otherwise.
     */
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