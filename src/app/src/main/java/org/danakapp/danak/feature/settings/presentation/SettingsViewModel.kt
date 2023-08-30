package org.danakapp.danak.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.usecase.UpdateUserProgress
import org.danakapp.danak.feature.settings.domain.usecase.ValidateExplorerPassword
import org.danakapp.danak.feature.settings.domain.usecase.ValidateProgressPassword
import org.danakapp.danak.feature.unit.domain.usecase.GetUnitDetail
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

/**
 * This class represents a settings view model that is annotated with [@HiltViewModel].
 *
 * It is used to provide data and handle business logic related to the settings screen.
 *
 * @see HiltViewModel
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val getUnitDetail: GetUnitDetail,
    private val validateProgressPassword: ValidateProgressPassword,
    private val updateUserProgress: UpdateUserProgress,
    private val validateExplorerPassword: ValidateExplorerPassword
) : ViewModel() {
    private val _uiEvents = Channel<SettingsUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * This function is used to submit a password and handle various events based on the password submitted.
     * <p>
     * The function retrieves the available passwords from the stateHandle and checks if the submitted password matches any of the available passwords. Depending on the password, it triggers different UI events.
     * <p>
     * <b>Note:</b> The password can be a special keyword that triggers specific functionality. For example, if the password equals "refreshDB", it triggers a database refresh.
     *
     * @param password The password that is submitted by the user.
     */
    fun submitPassword(password: String) {
        val availablePasswords = stateHandle.get<Array<String>>("availablePasswords")!!
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val activeListId = sessionData.activeList!!.id
        val unitsCountPerSession = sessionData.activeList!!.unitCountPerSession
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
                    when (val validateResult =
                        validateExplorerPassword(password, activeListId, unitsCountPerSession)) {
                        is Resource.Error -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerError(
                                    validateResult.message ?: StringResource(R.string.error)
                                )
                            )
                        }

                        is Resource.Loading -> {}
                        is Resource.Success -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerPasswordEntered(validateResult.data!!)
                            )
                        }
                    }
                }

                availablePasswords.contains("progress")
                        && password.startsWith(BuildConfig.PROGRESS_PASSWORD) -> {
                    when (val validateResult = validateProgressPassword(password, activeListId)) {
                        is Resource.Error -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    validateResult.message ?: StringResource(R.string.error)
                                )
                            )
                        }

                        is Resource.Loading -> {
                        }

                        is Resource.Success -> {
                            when (val updateResult = updateUserProgress(
                                Integer.parseInt(password.substring(BuildConfig.PROGRESS_PASSWORD.length)),
                                userId,
                                activeListId
                            )) {
                                is Resource.Error -> {
                                    _uiEvents.send(
                                        SettingsUiEvents.ProgressError(
                                            updateResult.message ?: StringResource(R.string.error)
                                        )
                                    )
                                }

                                is Resource.Loading -> {}
                                is Resource.Success -> {
                                    _uiEvents.send(SettingsUiEvents.ProgressUpdated)
                                }
                            }
                        }
                    }
                }

                availablePasswords.contains("refreshDB") && password == "refreshDB" -> {
                    _uiEvents.send(SettingsUiEvents.RefreshDatabaseEntered)
                }

                availablePasswords.contains("report") && password == "report" -> {
                    _uiEvents.send(SettingsUiEvents.ReportPasswordEntered)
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
        data class ExplorerError(val errorMessage: StringResource) : SettingsUiEvents()

        object ProgressUpdated : SettingsUiEvents()
        data class ProgressError(val errorMessage: StringResource) : SettingsUiEvents()

        object RefreshDatabaseEntered : SettingsUiEvents()

        object ErrorWrongPassword : SettingsUiEvents()

        object ReportPasswordEntered : SettingsUiEvents()
    }
}