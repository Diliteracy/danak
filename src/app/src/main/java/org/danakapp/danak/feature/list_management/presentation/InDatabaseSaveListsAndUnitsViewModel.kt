package org.danakapp.danak.feature.list_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.retry
import org.danakapp.danak.feature.list_management.domain.usecase.UpdateListsAndUnitsInDatabase
import javax.inject.Inject

/**
 * This class represents a ViewModel for saving lists and units in a database.
 *
 * It is annotated with [@HiltViewModel] for dependency injection and extends the [ViewModel] class.
 *
 * @see HiltViewModel
 * @see ViewModel
 */
@HiltViewModel
class InDatabaseSaveListsAndUnitsViewModel @Inject constructor(
    private val updateListsAndUnitsInDatabase: UpdateListsAndUnitsInDatabase
) : ViewModel() {
    private val _uiEvent = Channel<UiEvents>()
    val uiEvents = _uiEvent.receiveAsFlow()

    /**
     * Updates the database with the latest lists and units.
     *
     * This method calls the [updateListsAndUnitsInDatabase] function to update the database with the latest lists and units.
     * It listens for the update states and sends corresponding UI events through the [uiEvents] flow.
     */
    fun updateDatabase() {
        updateListsAndUnitsInDatabase().onEach {
            when (it) {
                UpdateListsAndUnitsInDatabase.State.UpdateInProgress,
                is UpdateListsAndUnitsInDatabase.State.UpdateFailed -> {
                }
                UpdateListsAndUnitsInDatabase.State.UpdateCompleted -> {
                    _uiEvent.send(UiEvents.UpdateCompleted)
                }
            }
        }
            .retry()
            .launchIn(viewModelScope)
    }

    sealed class UiEvents {
        object UpdateCompleted : UiEvents()
    }
}