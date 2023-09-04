package org.danakapp.danak.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.model.AdvancedSettingsQuestion
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.usecase.GetUserProgressInActiveList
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
    private val validateExplorerPassword: ValidateExplorerPassword,
    private val getUserProgressInActiveList: GetUserProgressInActiveList
) : ViewModel() {
    private val _uiEvents = Channel<SettingsUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _advancedSettingsQuestion = MutableStateFlow<AdvancedSettingsQuestion?>(null)
    val advancedSettingsQuestion = _advancedSettingsQuestion.asStateFlow()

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
                        && input.startsWith("explorer") -> {
                    when (val validateResult =
                        validateExplorerPassword(input, activeListId, unitsCountPerSession)) {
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
                        && input.startsWith(BuildConfig.PROGRESS_PASSWORD) -> {
                    when (val validateResult = validateProgressPassword(input, activeListId)) {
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
                                Integer.parseInt(input.substring(BuildConfig.PROGRESS_PASSWORD.length)),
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
                availablePasswords.contains("refreshDB") && input == "refreshDB" -> {
                    _uiEvents.send(SettingsUiEvents.RefreshDatabaseEntered)
                }
                availablePasswords.contains("report") && input == "report" -> {
                    _uiEvents.send(SettingsUiEvents.ReportPasswordEntered)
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
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvents.send(
                        SettingsUiEvents.UserProgressInActiveListRetrieved(result.data!!)
                    )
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

        object ErrorWrongAnswer : SettingsUiEvents()

        object ReportPasswordEntered : SettingsUiEvents()

        data class UserProgressInActiveListRetrieved(val listProgress: ListProgress) :
            SettingsUiEvents()

        object RightAdvancedSettingsAnswerEntered : SettingsUiEvents()
    }
}