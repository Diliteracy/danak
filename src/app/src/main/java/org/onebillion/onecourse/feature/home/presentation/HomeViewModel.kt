package org.onebillion.onecourse.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _uiEvents = Channel<SplashScreenUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun onBigButtonClick() {
        viewModelScope.launch {
            _uiEvents.send(SplashScreenUiEvents.UserReadyForStudy)
        }
    }

    sealed class SplashScreenUiEvents {
        object UserReadyForStudy : SplashScreenUiEvents()
    }
}