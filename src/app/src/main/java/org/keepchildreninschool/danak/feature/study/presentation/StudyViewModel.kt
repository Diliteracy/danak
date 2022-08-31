package org.keepchildreninschool.danak.feature.study.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.SessionData
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.study.domain.usecase.*
import org.keepchildreninschool.danak.feature.study.domain.model.Unit
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getSessionStudyUnits: GetSessionStudyUnits,
    private val getStudyUnitIndex: GetStudyUnitIndex,
    private val increaseStudyUnitIndex: IncreaseStudyUnitIndex,
    private val getSessionStarColors: GetSessionStarColors,
    private val setStudyWorkDayComplete: SetStudyWorkDayComplete,
    private val getLastCompletedStudyUnitStep: GetLastCompletedStudyUnitStep,
    private val advanceUserProgress: AdvanceUserProgress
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

    fun onUnitIconClick() {
        viewModelScope.launch {
            val unit = _sessionUnits.value!![_sessionStudyUnitIndex - 1]

            _uiEvents.send(
                StudyUiEvents.ReadyForStartUnit(
                    unit.id,
                    _sessionStarColors.value!![_sessionStudyUnitIndex - 1]
                )
            )
        }
    }

    fun submitUserProgress() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        viewModelScope.launch {
            when (val resource = advanceUserProgress(userId, listId)) {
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