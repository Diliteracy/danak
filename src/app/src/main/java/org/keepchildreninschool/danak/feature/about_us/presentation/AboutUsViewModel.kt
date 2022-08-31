package org.keepchildreninschool.danak.feature.about_us.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.feature.about_us.domain.usecase.DisableAboutUs
import javax.inject.Inject

@HiltViewModel
class AboutUsViewModel @Inject constructor(
    private val disableAboutUs: DisableAboutUs
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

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

    sealed class UiEvents {
        object TimerFinished : UiEvents()
    }
}