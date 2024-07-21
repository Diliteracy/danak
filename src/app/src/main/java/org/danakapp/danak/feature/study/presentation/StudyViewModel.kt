package org.danakapp.danak.feature.study.presentation

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.danakapp.danak.R
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.study.domain.model.DiagnosticsQuestion
import org.danakapp.danak.feature.study.domain.model.DiagnosticsQuestionResult
import org.danakapp.danak.feature.study.domain.model.Unit
import org.danakapp.danak.feature.study.domain.usecase.AdvanceUserProgress
import org.danakapp.danak.feature.study.domain.usecase.GetLastCompletedStudyUnitStep
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStarColors
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStudyUnits
import org.danakapp.danak.feature.study.domain.usecase.GetStudyUnitIndex
import org.danakapp.danak.feature.study.domain.usecase.IncreaseStudyUnitIndex
import org.danakapp.danak.feature.study.domain.usecase.SaveUserDiagnosticsActivity
import org.danakapp.danak.feature.study.domain.usecase.SetStudyWorkDayComplete
import org.onebillion.onecourse.unit.oc_diagnostics.OC_DiagnosticsQuestion
import javax.inject.Inject

/**
 * This class represents a StudyViewModel in an Android application.
 * It is annotated with the [@HiltViewModel] annotation to enable dependency injection.
 *
 */
@HiltViewModel
class StudyViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getSessionStudyUnits: GetSessionStudyUnits,
    private val getStudyUnitIndex: GetStudyUnitIndex,
    private val increaseStudyUnitIndex: IncreaseStudyUnitIndex,
    private val getSessionStarColors: GetSessionStarColors,
    private val setStudyWorkDayComplete: SetStudyWorkDayComplete,
    private val getLastCompletedStudyUnitStep: GetLastCompletedStudyUnitStep,
    private val advanceUserProgress: AdvanceUserProgress,
    private val saveUserDiagnosticsActivity: SaveUserDiagnosticsActivity
) : ViewModel() {
    private val _sessionUnits = MutableStateFlow<List<Unit>?>(null)
    val sessionUnits = _sessionUnits.asStateFlow()

    private val _sessionStudyUnitIndex: Int
        get() {
            var result = 1
            runBlocking {
                val sessionData = sessionState.get<SessionData>("sessionData")!!
                val userId = sessionData.activeUser!!.id
                val listId = sessionData.activeList!!.id
                when (val usecaseResult = getStudyUnitIndex(userId, listId)) {
                    is GetStudyUnitIndex.State.Succeed -> {
                        result = usecaseResult.studyUnitIndex
                    }

                    is GetStudyUnitIndex.State.Failed -> {}
                }
            }
            return result
        }

    private val _sessionStarColors = MutableStateFlow<List<Int>?>(null)

    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private var _unitStartTime: Long = 0
    private var _unitEndTime: Long = 0

    /**
     * The startStudy function is used to initiate a study session for the active user and list.
     *
     * This function retrieves the session data, user ID, and list ID from the session state. It then launches a coroutine
     * to fetch the study units and star colors for the session. If any errors occur during these operations, an error message
     * is sent through the _uiEvents channel. If the operations are successful, the study session is started and the UI is updated
     * accordingly.
     *
     */
    fun startStudy() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        val listUnitCountPerSession = sessionData.activeList!!.unitCountPerSession
        viewModelScope.launch {
            if (_sessionUnits.value == null) {
                when (val result = getSessionStudyUnits(userId, listId, listUnitCountPerSession)) {
                    is GetSessionStudyUnits.State.Succeed -> {
                        _sessionUnits.value = result.units
                    }

                    is GetSessionStudyUnits.State.Failed -> {
                        _uiEvents.send(
                            UiEvents.ErrorStartingStudy(
                                R.string.error_get_session_study_units
                            )
                        )
                        return@launch
                    }
                }
            }

            if (_sessionStarColors.value == null) {
                when (val result = getSessionStarColors(_sessionUnits.value!!.size)) {
                    is GetSessionStarColors.State.Succeed -> {
                        _sessionStarColors.value = result.starColors
                    }

                    is GetSessionStarColors.State.Failed -> {
                        _uiEvents.send(
                            UiEvents.ErrorStartingStudy(
                                R.string.error_get_session_star_colors
                            )
                        )
                        return@launch
                    }
                }
            }

            _uiEvents.send(
                UiEvents.StudyStarted(
                    _sessionUnits.value!!.size,
                    _sessionStarColors.value!!.subList(0, _sessionStudyUnitIndex - 1)
                )
            )

            if (_sessionStudyUnitIndex > _sessionUnits.value!!.size) {
                setStudyWorkDayComplete(userId, listId)
                _uiEvents.send(UiEvents.StudyCompleted)
                return@launch
            }

            _uiEvents.send(
                UiEvents.ReadyForStudyUnit(
                    _sessionStudyUnitIndex,
                    _sessionUnits.value!!.size
                )
            )
        }
    }

    /**
     * The prepareStudyUnit function is used to prepare the next study unit for the active user and list.
     *
     * This function retrieves the session data, user ID, and list ID from the session state. It then launches a coroutine
     * to fetch the last completed study unit step for the user and list. Depending on the result of this operation and the
     * current study unit index, a different event is sent through the _uiEvents channel to update the UI.
     *
     */
    fun prepareStudyUnit() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        val listUnitCountPerSession = sessionData.activeList!!.unitCountPerSession
        viewModelScope.launch {
            val unitIcon =
                getStudyUnitIconPath(_sessionUnits.value!![_sessionStudyUnitIndex - 1].icon)

            when (val result = getLastCompletedStudyUnitStep(userId, listId)) {
                is GetLastCompletedStudyUnitStep.State.Succeed -> {
                    when {
                        result.lastCompletedUnitStep >= listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 1 -> {
                            _uiEvents.send(
                                UiEvents.FirstUnitOfTheDayForUserWithExperience(unitIcon)
                            )
                        }

                        result.lastCompletedUnitStep < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 1 -> {
                            _uiEvents.send(
                                UiEvents.FirstUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }

                        result.lastCompletedUnitStep < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 2 -> {
                            _uiEvents.send(
                                UiEvents.SecondUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }

                        result.lastCompletedUnitStep < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 3 -> {
                            _uiEvents.send(
                                UiEvents.ThirdUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }

                        result.lastCompletedUnitStep < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 4 -> {
                            _uiEvents.send(
                                UiEvents.FourthUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }

                        else -> {
                            _uiEvents.send(
                                UiEvents.OtherUnitsOfTheDay(unitIcon)
                            )
                        }
                    }
                }

                is GetLastCompletedStudyUnitStep.State.Failed -> {
                    _uiEvents.send(
                        UiEvents.ErrorPreparingNextStudyUnit(
                            R.string.error_get_last_completed_unit_step
                        )
                    )
                }
            }
        }
    }

    /**
     * The onUnitIconClick function is triggered when the user clicks on a study unit icon.
     *
     * This function retrieves the selected study unit from the session units list based on the current study unit index.
     * It then sends a StudyUiEvents.ReadyForStartUnit event through the _uiEvents channel, indicating that the user is ready
     * to start the selected unit. The event includes the unit ID and the corresponding star color from the session star colors list.
     *
     */
    fun onUnitIconClick() {
        viewModelScope.launch {
            _unitStartTime = SystemClock.elapsedRealtime()
            val unit = _sessionUnits.value!![_sessionStudyUnitIndex - 1]
            _uiEvents.send(
                UiEvents.ReadyForStartUnit(
                    unit.id,
                    _sessionStarColors.value!![_sessionStudyUnitIndex - 1]
                )
            )
        }
    }


    /**
     * The submitUserProgress function is used to submit the user's progress in the current study session.
     *
     * This function retrieves the session data from the session state, including the active user and active list.
     * It then calls the advanceUserProgress function to update the user's progress for the specified user and list.
     *
     * If an error occurs during the progress submission, an error event is sent through the _uiEvents channel,
     * indicating the error message. If the progress submission is in progress (loading state), nothing happens.
     * If the progress submission is successful, a StudyUiEvents.StudyUnitCompleted event is sent through the _uiEvents channel,
     * indicating the completion of the current study unit. The event includes the index of the completed study unit and
     * the corresponding star color from the session star colors list. The function then prepares the next study unit.
     */
    fun submitUserProgress() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        _unitEndTime = SystemClock.elapsedRealtime()
        viewModelScope.launch {
            when (advanceUserProgress(userId, listId, _unitEndTime - _unitStartTime)) {
                AdvanceUserProgress.State.Succeed -> {
                    _uiEvents.send(
                        UiEvents.StudyUnitCompleted(
                            _sessionStudyUnitIndex - 1,
                            _sessionStarColors.value!![_sessionStudyUnitIndex - 1]
                        )
                    )
                    prepareNextStudyUnit()
                }

                is AdvanceUserProgress.State.Failed -> {
                    _uiEvents.send(
                        UiEvents.ErrorSubmittingUserProgress(
                            R.string.error_advance_user_progress
                        )
                    )
                }
            }
        }
    }

    /**
     * Submits user activity in the passed diagnostics unit.
     *
     * @param totalQuestionsCount The total number of questions asked.
     * @param wrongAnswersCount The total number of wrong answers given by the user.
     * @param askedQuestions The data of all questions in the passed diagnostics unit.
     * @param remedialUnits The remedial units' id which will be saved for user.
     * null if there isn't any remedial unit.
     */
    fun submitDiagnosticsActivity(
        totalQuestionsCount: Int,
        wrongAnswersCount: Int,
        askedQuestions: List<OC_DiagnosticsQuestion>,
        remedialUnits: List<String>? = null
    ) {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        _unitEndTime = SystemClock.elapsedRealtime()

        viewModelScope.launch {
            when (saveUserDiagnosticsActivity(
                userId = userId,
                listId = listId,
                timeSpent = _unitEndTime - _unitStartTime,
                totalQuestionsCount = totalQuestionsCount,
                wrongAnswersCount = wrongAnswersCount,
                askedQuestions = askedQuestions.map { question ->
                    val parameters = question.distractors +
                            question.correctAnswers.map { it.toString() } +
                            question.additionalInformation.entries.map { "${it.key}: ${it.value}" }
                    DiagnosticsQuestion(
                        eventId = question.eventUUID,
                        parameters = parameters,
                        correctAnswers = question.correctAnswers.map { it.toString() },
                        result = DiagnosticsQuestionResult.valueOf(question.result)
                    )
                })) {
                SaveUserDiagnosticsActivity.State.Succeed -> {
                    _uiEvents.send(
                        UiEvents.StudyUnitCompleted(
                            _sessionStudyUnitIndex - 1,
                            _sessionStarColors.value!![_sessionStudyUnitIndex - 1]
                        )
                    )
                    prepareNextStudyUnit()
                }

                is SaveUserDiagnosticsActivity.State.Failed -> {
                    _uiEvents.send(
                        UiEvents.ErrorSubmittingUserProgress(
                            R.string.error_advance_user_progress
                        )
                    )
                }
            }
        }
    }

    /**
     * This function is used to prepare the next study unit in the session.
     * The function retrieves the session data from the session state. It then gets the user ID and list ID from the session data.
     * The study unit index is increased using the increaseStudyUnitIndex() function.
     * If the session study unit index is greater than the size of the session units list, the study work day is marked as complete and the StudyCompleted event is sent.
     * Otherwise, the ReadyForStudyUnit event is sent with the current study unit index and the size of the session units list.

     */
    private suspend fun prepareNextStudyUnit() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        increaseStudyUnitIndex(userId, listId)
        if (_sessionStudyUnitIndex > _sessionUnits.value!!.size) {
            setStudyWorkDayComplete(userId, listId)
            _uiEvents.send(UiEvents.StudyCompleted)
        } else {
            _uiEvents.send(
                UiEvents.ReadyForStudyUnit(
                    _sessionStudyUnitIndex,
                    _sessionUnits.value!!.size
                )
            )
        }
    }

    /**
     * This function is used to retrieve the path of the study unit icon based on the icon name.
     *
     * @param iconName The name of the icon.
     * @return The path of the study unit icon.
     */
    private fun getStudyUnitIconPath(iconName: String): String {
        return "masterlists/icons/$iconName.png"
    }

    sealed class UiEvents {
        data class StudyStarted(
            val currentSessionUnitsCount: Int,
            val starColors: List<Int>
        ) :
            UiEvents()

        object StudyCompleted : UiEvents()

        data class ReadyForStudyUnit(
            val currentStudyUnitIndex: Int,
            val sessionUnitsCount: Int
        ) : UiEvents()

        data class ReadyForStartUnit(val unitId: String, val starColor: Int) : UiEvents()

        data class StudyUnitCompleted(val starIndex: Int, val starColor: Int) : UiEvents()

        data class FirstUnitOfTheDayForUserWithExperience(val unitIcon: String) : UiEvents()

        data class FirstUnitOfTheDayForUserWithoutExperience(val unitIcon: String) : UiEvents()

        data class SecondUnitOfTheDayForUserWithoutExperience(val unitIcon: String) :
            UiEvents()

        data class ThirdUnitOfTheDayForUserWithoutExperience(val unitIcon: String) : UiEvents()

        data class FourthUnitOfTheDayForUserWithoutExperience(val unitIcon: String) :
            UiEvents()

        data class OtherUnitsOfTheDay(val unitIcon: String) : UiEvents()

        data class ErrorStartingStudy(val errorMessageId: Int) :
            UiEvents()

        data class ErrorPreparingNextStudyUnit(val errorMessageId: Int) :
            UiEvents()

        data class ErrorSubmittingUserProgress(val errorMessageId: Int) :
            UiEvents()
    }
}