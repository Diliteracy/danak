package org.onebillion.onecourse.feature.startup.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.SessionData
import org.onebillion.onecourse.feature.list_management.domain.model.toSessionDataList
import org.onebillion.onecourse.feature.list_management.domain.usecase.GetActiveStudyList
import org.onebillion.onecourse.feature.user_management.domain.model.toSessionDataUser
import org.onebillion.onecourse.feature.user_management.domain.usecase.GetActiveUser

@HiltViewModel
class StartupViewModel(
    private val getActiveStudyList: GetActiveStudyList,
    private val getActiveUser: GetActiveUser
) : ViewModel() {
    private val _uiEvents = Channel<StartupUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun retrieveSessionData() {
        var sessionData = SessionData()
        viewModelScope.launch {
            when (val userResource = getActiveUser()) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(activeUser = null)
                    _uiEvents.send(StartupUiEvents.ActiveUserNotFound(sessionData))
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    sessionData = sessionData.copy(
                        activeUser = userResource.data!!.toSessionDataUser())
                }
            }
            when (val listResource = getActiveStudyList(sessionData.activeUser!!.id)) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(activeList = null)
                    _uiEvents.send(StartupUiEvents.ActiveListNotFound(sessionData))
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    sessionData = sessionData.copy(
                        activeList = listResource.data!!.toSessionDataList())
                }
            }
            //
        }
    }

    sealed class StartupUiEvents {
        data class AssetsNotComplete(val sessionData: SessionData) : StartupUiEvents()

        data class ActiveUserNotFound(val sessionData: SessionData) : StartupUiEvents()

        data class ActiveListNotFound(val sessionData: SessionData) : StartupUiEvents()

        data class StudyWorkDayIsComplete(val sessionData: SessionData) :
            StartupUiEvents()

        data class StudyWorkDayIsNotComplete(val sessionData: SessionData) :
            StartupUiEvents()
    }
}