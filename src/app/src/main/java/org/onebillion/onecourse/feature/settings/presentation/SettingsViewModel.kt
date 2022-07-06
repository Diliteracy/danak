package org.onebillion.onecourse.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.core.Resource
import org.onebillion.onecourse.feature.unit.domain.usecase.GetUnitDetail
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val getUnitDetail: GetUnitDetail
) : ViewModel() {
    private val _uiEvents = Channel<SettingsUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun submitPassword(password: String) {
        val availablePasswords = stateHandle.get<Array<String>>("availablePasswords")!!
        viewModelScope.launch {
            when {
                availablePasswords.contains(ConfigManager.getInstance().reviewPassword)
                        && password == ConfigManager.getInstance().reviewPassword -> {
                    _uiEvents.send(SettingsUiEvents.ReviewPasswordEntered)
                }
                availablePasswords.contains(ConfigManager.getInstance().returnFromReviewPassword)
                        && password == ConfigManager.getInstance().returnFromReviewPassword -> {
                    _uiEvents.send(SettingsUiEvents.ReturnFromReviewPasswordEntered)
                }
                availablePasswords.contains(ConfigManager.getInstance().listManagementPassword)
                        && password == ConfigManager.getInstance().listManagementPassword -> {
                    _uiEvents.send(SettingsUiEvents.ListManagementPasswordEntered)
                }
                availablePasswords.contains(ConfigManager.getInstance().userManagementPassword)
                        && password == ConfigManager.getInstance().userManagementPassword -> {
                    _uiEvents.send(SettingsUiEvents.UserManagementPasswordEntered)
                }
                availablePasswords.contains(ConfigManager.getInstance().exitNightModePassword)
                        && password == ConfigManager.getInstance().exitNightModePassword -> {
                    _uiEvents.send(SettingsUiEvents.ExitNightModePasswordEntered)
                }
                availablePasswords.contains("startUnit")
                        && password.startsWith("@") -> {
                    val unitId = password.substring(1)
                    when (getUnitDetail(unitId)) {
                        is Resource.Error -> {
                            _uiEvents.send(SettingsUiEvents.StartUnitErrorUnitNotFound)
                        }
                        is Resource.Loading -> {}
                        is Resource.Success -> {
                            _uiEvents.send(SettingsUiEvents.StartUnitPasswordEntered(unitId))
                        }
                    }
                }
                availablePasswords.contains("explorer")
                        && password.startsWith("explorer") -> {
                            // TODO
                }
                availablePasswords.contains("progress")
                        && password.startsWith("progress") -> {
                            // TODO
                }
                else -> {
                    _uiEvents.send(SettingsUiEvents.ErrorWrongPassword)
                }
            }
        }
    }

    sealed class SettingsUiEvents {
        object ReviewPasswordEntered : SettingsUiEvents()
        object ReturnFromReviewPasswordEntered : SettingsUiEvents()
        object ListManagementPasswordEntered : SettingsUiEvents()
        object UserManagementPasswordEntered : SettingsUiEvents()
        object ExitNightModePasswordEntered : SettingsUiEvents()

        data class StartUnitPasswordEntered(val unitId: String) : SettingsUiEvents()
        object StartUnitErrorUnitNotFound : SettingsUiEvents()

        data class ExplorerPasswordEntered(val pageNumber: Int) : SettingsUiEvents()
        object ExplorerErrorPageNotFound : SettingsUiEvents()

        object ProgressErrorWrongNumber : SettingsUiEvents()

        object ErrorWrongPassword : SettingsUiEvents()
    }
}