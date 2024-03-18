package org.danakapp.danak.feature.list_management.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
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

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lists = MutableStateFlow<List<ListWithUserProgress>?>(null)
    val lists = _lists.asStateFlow()

    /**
     * Starts the list management process.
     *
     * This method retrieves the session data from the session state and extracts the user ID from it.
     * It then calls the [getStudyListsWithProgressStatus] function to retrieve study lists with their progress status.
     */
    fun startListManagement() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        getStudyListsWithProgressStatus(userId).onEach {
            when (it) {
                GetStudyListsWithProgressStatus.State.Loading -> {
                    _isLoading.value = true
                }

                is GetStudyListsWithProgressStatus.State.Succeed -> {
                    _isLoading.value = false
                    _lists.value = it.lists
                }

                is GetStudyListsWithProgressStatus.State.Failed -> {
                    _isLoading.value = false
                    _lists.value = null
                }
            }
        }.launchIn(viewModelScope)
    }

    /**
     * Handles the click event when a list is started.
     *
     * @param listId The ID of the list to start.
     */
    fun onStartClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                ChangeActiveStudyList.State.Succeed -> {
                    _uiEvent.send(
                        ListManagementUiEvents.ActiveListChanged
                    )
                }

                is ChangeActiveStudyList.State.Failed -> {}
            }
        }
    }


    /**
     * Handles the click event when the "Start Over" button is clicked.
     *
     * @param listId The ID of the list to start over.
     */
    fun onStartOverClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                ChangeActiveStudyList.State.Succeed -> {
                    when (removeUserProgressInList(userId, listId)) {
                        RemoveUserProgressInList.State.Succeed -> {
                            _uiEvent.send(
                                ListManagementUiEvents.ActiveListChanged
                            )
                        }

                        is RemoveUserProgressInList.State.Failed -> {}
                    }
                }

                is ChangeActiveStudyList.State.Failed -> {}
            }
        }
    }

    /**
     * Handles the click event when the "Continue" button is clicked.
     *
     * @param listId The ID of the list to continue.
     */
    fun onContinueClick(listId: Long) {
        viewModelScope.launch {
            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id
            when (changeActiveStudyList(userId, listId)) {
                ChangeActiveStudyList.State.Succeed -> {
                    _uiEvent.send(
                        ListManagementUiEvents.ActiveListChanged
                    )
                }

                is ChangeActiveStudyList.State.Failed -> {}
            }
        }
    }

    sealed class ListManagementUiEvents {
        object ActiveListChanged : ListManagementUiEvents()
    }
}