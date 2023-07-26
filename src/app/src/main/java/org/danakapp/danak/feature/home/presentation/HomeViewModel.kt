package org.danakapp.danak.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The HomeViewModel class represents a ViewModel that handles the business logic for the home screen of the application.
 * It is annotated with @HiltViewModel for dependency injection.
 */
@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _uiEvents = Channel<HomeUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * Handles the event when the user clicks the big button.
     * Sends a UserReadyForStudy event through the uiEvents channel.
     */
    fun onBigButtonClick() {
        viewModelScope.launch {
            _uiEvents.send(HomeUiEvents.UserReadyForStudy)
        }
    }

    sealed class HomeUiEvents {
        object UserReadyForStudy : HomeUiEvents()
    }
}