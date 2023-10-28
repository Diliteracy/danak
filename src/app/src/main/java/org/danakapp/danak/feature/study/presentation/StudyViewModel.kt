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
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.model.Unit
import org.danakapp.danak.feature.study.domain.usecase.AdvanceUserProgress
import org.danakapp.danak.feature.study.domain.usecase.GetLastCompletedStudyUnitStep
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStarColors
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStudyUnits
import org.danakapp.danak.feature.study.domain.usecase.GetStudyUnitIndex
import org.danakapp.danak.feature.study.domain.usecase.IncreaseStudyUnitIndex
import org.danakapp.danak.feature.study.domain.usecase.SaveRemedialUnitsForUser
import org.danakapp.danak.feature.study.domain.usecase.SetStudyWorkDayComplete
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
    private val saveRemedialUnitsForUser: SaveRemedialUnitsForUser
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
                when (val resource = getStudyUnitIndex(userId, listId)) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        result = resource.data!!
                    }
                }
            }
            return result
        }

    private val _sessionStarColors = MutableStateFlow<List<Int>?>(null)

    private val _uiEvents = Channel<StudyUiEvents>()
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
                when (val resource =
                    getSessionStudyUnits(userId, listId, listUnitCountPerSession)) {
                    is Resource.Error -> {
                        _uiEvents.send(
                            StudyUiEvents.ErrorStartingStudy(
                                resource.message ?: StringResource(R.string.error)
                            )
                        )
                        return@launch
                    }
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _sessionUnits.value = resource.data
                    }
                }
            }

            if (_sessionStarColors.value == null) {
                when (val resource = getSessionStarColors(_sessionUnits.value!!.size)) {
                    is Resource.Error -> {
                        _uiEvents.send(
                            StudyUiEvents.ErrorStartingStudy(
                                resource.message ?: StringResource(R.string.error)
                            )
                        )
                        return@launch
                    }
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _sessionStarColors.value = resource.data
                    }
                }
            }

            _uiEvents.send(
                StudyUiEvents.StudyStarted(
                    _sessionUnits.value!!.size,
                    _sessionStarColors.value!!.subList(0, _sessionStudyUnitIndex - 1)
                )
            )

            if (_sessionStudyUnitIndex > _sessionUnits.value!!.size) {
                setStudyWorkDayComplete(userId, listId)
                _uiEvents.send(StudyUiEvents.StudyCompleted)
                return@launch
            }

            _uiEvents.send(
                StudyUiEvents.ReadyForStudyUnit(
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

            when (val resource = getLastCompletedStudyUnitStep(userId, listId)) {
                is Resource.Error -> {
                    _uiEvents.send(
                        StudyUiEvents.ErrorPreparingNextStudyUnit(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    when {
                        resource.data!! >= listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 1 -> {
                            _uiEvents.send(
                                StudyUiEvents.FirstUnitOfTheDayForUserWithExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 1 -> {
                            _uiEvents.send(
                                StudyUiEvents.FirstUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 2 -> {
                            _uiEvents.send(
                                StudyUiEvents.SecondUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 3 -> {
                            _uiEvents.send(
                                StudyUiEvents.ThirdUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && _sessionStudyUnitIndex == 4 -> {
                            _uiEvents.send(
                                StudyUiEvents.FourthUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        else -> {
                            _uiEvents.send(
                                StudyUiEvents.OtherUnitsOfTheDay(unitIcon)
                            )
                        }
                    }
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
                StudyUiEvents.ReadyForStartUnit(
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
            when (val resource = advanceUserProgress(userId, listId, _unitEndTime - _unitStartTime)) {
                is Resource.Error -> {
                    _uiEvents.send(
                        StudyUiEvents.ErrorSubmittingUserProgress(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _uiEvents.send(
                        StudyUiEvents.StudyUnitCompleted(
                            _sessionStudyUnitIndex - 1,
                            _sessionStarColors.value!![_sessionStudyUnitIndex - 1]
                        )
                    )
                    prepareNextStudyUnit()
                }
            }
        }
    }

    fun submitRemedialUnits(remedialUnits: List<String>) {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        viewModelScope.launch {
            when (val result = saveRemedialUnitsForUser(userId, listId, remedialUnits)) {
                is SaveRemedialUnitsForUser.State.Error -> {

                }

                SaveRemedialUnitsForUser.State.RemedialUnitsSaved -> {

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
            _uiEvents.send(StudyUiEvents.StudyCompleted)
        } else {
            _uiEvents.send(
                StudyUiEvents.ReadyForStudyUnit(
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
        return "masterlists/community_fa/icons/$iconName.png"
    }

    sealed class StudyUiEvents {
        data class StudyStarted(
            val currentSessionUnitsCount: Int,
            val starColors: List<Int>
        ) :
            StudyUiEvents()

        object StudyCompleted : StudyUiEvents()

        data class ReadyForStudyUnit(
            val currentStudyUnitIndex: Int,
            val sessionUnitsCount: Int
        ) : StudyUiEvents()

        data class ReadyForStartUnit(val unitId: String, val starColor: Int) : StudyUiEvents()

        data class StudyUnitCompleted(val starIndex: Int, val starColor: Int) : StudyUiEvents()

        data class FirstUnitOfTheDayForUserWithExperience(val unitIcon: String) : StudyUiEvents()

        data class FirstUnitOfTheDayForUserWithoutExperience(val unitIcon: String) : StudyUiEvents()

        data class SecondUnitOfTheDayForUserWithoutExperience(val unitIcon: String) :
            StudyUiEvents()

        data class ThirdUnitOfTheDayForUserWithoutExperience(val unitIcon: String) : StudyUiEvents()

        data class FourthUnitOfTheDayForUserWithoutExperience(val unitIcon: String) :
            StudyUiEvents()

        data class OtherUnitsOfTheDay(val unitIcon: String) : StudyUiEvents()

        data class ErrorStartingStudy(val errorMessage: StringResource) :
            StudyUiEvents()

        data class ErrorPreparingNextStudyUnit(val errorMessage: StringResource) :
            StudyUiEvents()

        data class ErrorSubmittingUserProgress(val errorMessage: StringResource) :
            StudyUiEvents()
    }
}