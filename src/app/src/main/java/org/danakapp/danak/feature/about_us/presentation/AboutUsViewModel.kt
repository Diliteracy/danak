package org.danakapp.danak.feature.about_us.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.about_us.domain.usecase.DisableAboutUs
import javax.inject.Inject
/**
 * This class represents the ViewModel for the About Us feature in the application.
 * It extends the ViewModel class provided by the Android Jetpack library.
 * It uses Kotlin coroutines for asynchronous operations and Dagger Hilt for dependency injection.
 *
 * @constructor Creates an instance of AboutUsViewModel with the provided DisableAboutUs use case.
 *
 * @param disableAboutUs The use case for disabling the About Us feature.
 *
 * @property _uiEvents The private channel for sending UI events to the UI layer.
 * @property uiEvents The public flow of UI events received from the private channel.
 *
 * @since 1.0
 */
@HiltViewModel
class AboutUsViewModel @Inject constructor(
    private val disableAboutUs: DisableAboutUs
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()
    /**
     * Starts a timer for 15 seconds and disables the About Us feature upon completion.
     * Sends a TimerFinished event to the UI layer upon successful completion.
     *
     * @since 1.0
     */
    fun startTimer() {
        viewModelScope.launch {
            delay(15000)
            when (disableAboutUs()) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvents.send(UiEvents.TimerFinished)
                }
            }
        }
    }
    /**
     * Sealed class representing the possible UI events for the About Us feature.
     *
     * @since 1.0
     */
    sealed class UiEvents {
        object TimerFinished : UiEvents()
    }
}