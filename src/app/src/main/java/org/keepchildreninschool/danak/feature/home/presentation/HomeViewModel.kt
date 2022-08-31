package org.keepchildreninschool.danak.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _uiEvents = Channel<HomeUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun onBigButtonClick() {
        viewModelScope.launch {
            _uiEvents.send(HomeUiEvents.UserReadyForStudy)
        }
    }

    sealed class HomeUiEvents {
        object UserReadyForStudy : HomeUiEvents()
    }
}