package org.danakapp.danak.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.settings.domain.model.AdvancedSettingsQuestion
import org.danakapp.danak.feature.settings.domain.model.DeviceInfo
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.usecase.GetDeviceInfo
import org.danakapp.danak.feature.settings.domain.usecase.GetUnitDetail
import org.danakapp.danak.feature.settings.domain.usecase.GetUserProgressInActiveList
import org.danakapp.danak.feature.settings.domain.usecase.ResetAssetsInfo
import org.danakapp.danak.feature.settings.domain.usecase.UpdateUserProgress
import org.danakapp.danak.feature.settings.domain.usecase.ValidateExplorerPassword
import org.danakapp.danak.feature.settings.domain.usecase.ValidateProgressPassword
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
    private val validateExplorerPassword: ValidateExplorerPassword,
    private val getUserProgressInActiveList: GetUserProgressInActiveList,
    private val resetAssetsInfo: ResetAssetsInfo,
    private val getDeviceInfo: GetDeviceInfo
) : ViewModel() {
    private val _uiEvents = Channel<SettingsUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _advancedSettingsQuestion = MutableStateFlow<AdvancedSettingsQuestion?>(null)
    val advancedSettingsQuestion = _advancedSettingsQuestion.asStateFlow()

    private val _deviceInfo = MutableStateFlow<DeviceInfo?>(null)
    val deviceInfo = _deviceInfo.asStateFlow()

    /**
     * This function is used to submit a input and handle various events based on the input submitted.
     * <p>
     * The function retrieves the available passwords from the stateHandle and checks if the submitted input matches any of the available passwords. Depending on the password, it triggers different UI events.
     * <p>
     * <b>Note:</b> The input can be a special keyword that triggers specific functionality. For example, if the input equals "refreshDB", it triggers a database refresh.
     *
     * @param input The input that is submitted by the user.
     */
    fun submitUserInput(input: String) {
        val availablePasswords = stateHandle.get<Array<String>>("availablePasswords")!!
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val activeListId = sessionData.activeList!!.id
        val unitsCountPerSession = sessionData.activeList!!.unitCountPerSession
        viewModelScope.launch {
            when {
                availablePasswords.contains(ConfigManager.getInstance().reviewPassword)
                        && input == ConfigManager.getInstance().reviewPassword -> {
                    _uiEvents.send(SettingsUiEvents.ReviewPasswordEntered)
                }

                availablePasswords.contains(ConfigManager.getInstance().returnFromReviewPassword)
                        && input == ConfigManager.getInstance().returnFromReviewPassword -> {
                    _uiEvents.send(SettingsUiEvents.ReturnFromReviewPasswordEntered)
                }

                availablePasswords.contains(ConfigManager.getInstance().listManagementPassword)
                        && input == ConfigManager.getInstance().listManagementPassword -> {
                    _uiEvents.send(SettingsUiEvents.ListManagementPasswordEntered)
                }

                availablePasswords.contains(ConfigManager.getInstance().userManagementPassword)
                        && input == ConfigManager.getInstance().userManagementPassword -> {
                    _uiEvents.send(SettingsUiEvents.UserManagementPasswordEntered)
                }

                availablePasswords.contains(ConfigManager.getInstance().exitNightModePassword)
                        && input == ConfigManager.getInstance().exitNightModePassword -> {
                    _uiEvents.send(SettingsUiEvents.ExitNightModePasswordEntered)
                }

                availablePasswords.contains("startUnit")
                        && input.startsWith("@") -> {
                    val unitId = input.substring(1)
                    when (getUnitDetail(unitId)) {
                        is GetUnitDetail.State.Succeed -> {
                            _uiEvents.send(SettingsUiEvents.StartUnitPasswordEntered(unitId))
                        }

                        is GetUnitDetail.State.Failed -> {
                            _uiEvents.send(SettingsUiEvents.StartUnitErrorUnitNotFound)
                        }
                    }
                }

                availablePasswords.contains("explorer")
                        && input.startsWith("explorer") -> {
                    when (val result =
                        validateExplorerPassword(input, activeListId, unitsCountPerSession)) {
                        is ValidateExplorerPassword.State.Succeed -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerPasswordEntered(result.pageNumber)
                            )
                        }

                        ValidateExplorerPassword.State.PageNumberIsEmpty -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerPasswordEntered(1)
                            )
                        }

                        ValidateExplorerPassword.State.PageNumberIsLessThanOne -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerError(
                                    R.string.error_page_number_cannot_be_less_than_or_equal_to_zero
                                )
                            )
                        }

                        ValidateExplorerPassword.State.PageNumberIsMoreThanTotalPages -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerError(
                                    R.string.error_page_number_cannot_be_more_than_pages_count
                                )
                            )
                        }

                        ValidateExplorerPassword.State.PageNumberIsNotNumeric -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerError(
                                    R.string.error_page_number_must_be_numeric
                                )
                            )
                        }

                        is ValidateExplorerPassword.State.Failed -> {
                            _uiEvents.send(
                                SettingsUiEvents.ExplorerError(
                                    R.string.error_check_if_explorer_password_is_correct
                                )
                            )
                        }
                    }
                }

                availablePasswords.contains("progress")
                        && input.startsWith(BuildConfig.PROGRESS_PASSWORD) -> {
                    when (validateProgressPassword(input, activeListId)) {
                        ValidateProgressPassword.State.Succeed -> {
                            when (updateUserProgress(
                                Integer.parseInt(input.substring(BuildConfig.PROGRESS_PASSWORD.length)),
                                userId,
                                activeListId
                            )) {
                                UpdateUserProgress.State.Succeed -> {
                                    _uiEvents.send(SettingsUiEvents.ProgressUpdated)
                                }

                                is UpdateUserProgress.State.Failed -> {
                                    _uiEvents.send(
                                        SettingsUiEvents.ProgressError(
                                            R.string.error_update_user_progress
                                        )
                                    )
                                }
                            }
                        }

                        ValidateProgressPassword.State.ProgressIsEmpty -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    R.string.error_progress_cannot_be_empty
                                )
                            )
                        }

                        ValidateProgressPassword.State.ProgressIsLessThanZero -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    R.string.error_progress_cannot_be_less_than_zero
                                )
                            )
                        }

                        ValidateProgressPassword.State.ProgressIsMoreThanListSize -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    R.string.error_progress_cannot_be_more_than_list_size
                                )
                            )
                        }

                        ValidateProgressPassword.State.ProgressIsNotNumeric -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    R.string.error_progress_must_be_numeric
                                )
                            )
                        }

                        is ValidateProgressPassword.State.Failed -> {
                            _uiEvents.send(
                                SettingsUiEvents.ProgressError(
                                    R.string.error_check_if_progress_password_is_correct
                                )
                            )
                        }
                    }
                }

                availablePasswords.contains("refreshDB") && input == "refreshDB" -> {
                    _uiEvents.send(SettingsUiEvents.RefreshDatabaseEntered)
                }

                availablePasswords.contains("report") && input == "report" -> {
                    _uiEvents.send(SettingsUiEvents.ReportPasswordEntered)
                }

                availablePasswords.contains("assets") && input == "assets" -> {
                    when (resetAssetsInfo()) {
                        is ResetAssetsInfo.State.Failed -> {
                            _uiEvents.send(SettingsUiEvents.ErrorWrongAnswer)
                        }

                        ResetAssetsInfo.State.Succeed -> {
                            _uiEvents.send(SettingsUiEvents.AssetsPasswordEntered)
                        }
                    }
                }

                _advancedSettingsQuestion.value!!.answers.contains(input.lowercase()) -> {
                    _uiEvents.send(SettingsUiEvents.RightAdvancedSettingsAnswerEntered)
                }

                else -> {
                    _uiEvents.send(SettingsUiEvents.ErrorWrongAnswer)
                }
            }
        }
    }

    fun determineAdvancedSettingsQuestion(questions: Array<String>) {
        val question = questions.random()
        _advancedSettingsQuestion.value = AdvancedSettingsQuestion(
            question = question.substringBefore("|"),
            answers = question.substringAfter("|").split(",")
        )
    }

    fun retrieveUserProgress() {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id

        viewModelScope.launch {
            when (val result = getUserProgressInActiveList(userId, listId)) {
                is GetUserProgressInActiveList.State.Succeed -> {
                    _uiEvents.send(
                        SettingsUiEvents.UserProgressInActiveListRetrieved(result.progress)
                    )
                }

                is GetUserProgressInActiveList.State.Failed -> {}
            }
        }
    }

    fun retrieveDeviceInfo() {
        when (val result = getDeviceInfo()) {
            is GetDeviceInfo.State.Succeed -> {
                _deviceInfo.value = result.deviceInfo
            }

            is GetDeviceInfo.State.Failed -> {
                _deviceInfo.value = null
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
        data class ExplorerError(val errorMessageId: Int) : SettingsUiEvents()

        object ProgressUpdated : SettingsUiEvents()
        data class ProgressError(val errorMessageId: Int) : SettingsUiEvents()

        object RefreshDatabaseEntered : SettingsUiEvents()

        object ErrorWrongAnswer : SettingsUiEvents()

        object ReportPasswordEntered : SettingsUiEvents()

        data class UserProgressInActiveListRetrieved(val listProgress: ListProgress) :
            SettingsUiEvents()

        object RightAdvancedSettingsAnswerEntered : SettingsUiEvents()

        object AssetsPasswordEntered : SettingsUiEvents()
    }
}