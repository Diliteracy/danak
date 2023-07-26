package org.danakapp.danak.feature.list_management.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.list_management.domain.model.ListWithUserProgress
import org.danakapp.danak.feature.list_management.domain.usecase.ChangeActiveStudyList
import org.danakapp.danak.feature.list_management.domain.usecase.GetStudyListsWithProgressStatus
import org.danakapp.danak.feature.list_management.domain.usecase.RemoveUserProgressInList
import javax.inject.Inject

/**
 * This class represents a ViewModel for managing lists.
 *
 * It is annotated with [@HiltViewModel] for dependency injection.
 *
 * The ViewModel is responsible for managing the business logic and state related to lists.
 *
 * @see HiltViewModel
 */
@HiltViewModel
class ListManagementViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getStudyListsWithProgressStatus: GetStudyListsWithProgressStatus,
    private val changeActiveStudyList: ChangeActiveStudyList,
    private val removeUserProgressInList: RemoveUserProgressInList
) : ViewModel() {
    private val _uiEvent = Channel<ListManagementUiEvents>()
    val uiEvents = _uiEvent.receiveAsFlow()

    private val _listsState =
        MutableStateFlow<Resource<List<ListWithUserProgress>>>(Resource.Loading())
    val listsState = _listsState.asStateFlow()

    /**
     * Starts the list management process.
     *
     * This method retrieves the session data from the session state and extracts the user ID from it.
     * It then calls the [getStudyListsWithProgressStatus] function to retrieve study lists with their progress status.
     * The resulting lists are assigned to the [_listsState] LiveData object.
     *
     * @see getStudyListsWithProgressStatus
     * @see _listsState
     */
    fun startListManagement() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        getStudyListsWithProgressStatus(userId).onEach {
            _listsState.value = it
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the click event when a list is started.
     *
     * This method retrieves the session data from the session state and extracts the user ID from it.
     * It then calls the [changeActiveStudyList] function to change the active study list for the user.
     * The result of the function call is checked and appropriate actions are taken based on the result.
     * If the result is [Resource.Success], the [ListManagementUiEvents.ActiveListChanged] event is sent via the [_uiEvent] channel.
     *
     * @param listId The ID of the list to start.
     * @see changeActiveStudyList
     * @see _uiEvent
     * @see ListManagementUiEvents.ActiveListChanged
     */
    fun onStartClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvent.send(
                        ListManagementUiEvents.ActiveListChanged
                    )
                }
            }
        }
    }


    /**
     * Handles the click event when the "Start Over" button is clicked.
     *
     * This method retrieves the session data from the session state and extracts the user ID from it.
     * It then calls the [changeActiveStudyList] function to change the active study list for the user.
     * The result of the function call is checked and appropriate actions are taken based on the result.
     * If the result is [Resource.Success], the [removeUserProgressInList] function is called to remove the user's progress in the list.
     * If the removal is successful, the [ListManagementUiEvents.ActiveListChanged] event is sent via the [_uiEvent] channel.
     *
     * @param listId The ID of the list to start over.
     * @see changeActiveStudyList
     * @see removeUserProgressInList
     * @see _uiEvent
     * @see ListManagementUiEvents.ActiveListChanged
     */
    fun onStartOverClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    if (removeUserProgressInList(userId, listId) is Resource.Success) {
                        _uiEvent.send(
                            ListManagementUiEvents.ActiveListChanged
                        )
                    }
                }
            }
        }
    }

    /**
     * Handles the click event when the "Continue" button is clicked.
     *
     * This method retrieves the session data from the session state and extracts the user ID from it.
     * It then calls the [changeActiveStudyList] function to change the active study list for the user.
     * The result of the function call is checked and appropriate actions are taken based on the result.
     * If the result is [Resource.Success], the [ListManagementUiEvents.ActiveListChanged] event is sent via the [_uiEvent] channel.
     *
     * @param listId The ID of the list to continue.
     * @see changeActiveStudyList
     * @see _uiEvent
     * @see ListManagementUiEvents.ActiveListChanged
     */
    fun onContinueClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvent.send(
                        ListManagementUiEvents.ActiveListChanged
                    )
                }
            }
        }
    }

    sealed class ListManagementUiEvents {
        object ActiveListChanged : ListManagementUiEvents()
    }
}