package org.keepchildreninschool.danak.feature.list_management.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.SessionData
import org.keepchildreninschool.danak.feature.list_management.domain.model.ListWithUserProgress
import org.keepchildreninschool.danak.feature.list_management.domain.usecase.ChangeActiveStudyList
import org.keepchildreninschool.danak.feature.list_management.domain.usecase.GetStudyListsWithProgressStatus
import org.keepchildreninschool.danak.feature.list_management.domain.usecase.RemoveUserProgressInList
import javax.inject.Inject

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

    fun startListManagement() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        getStudyListsWithProgressStatus(userId).onEach {
            _listsState.value = it
        }.launchIn(viewModelScope)
    }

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