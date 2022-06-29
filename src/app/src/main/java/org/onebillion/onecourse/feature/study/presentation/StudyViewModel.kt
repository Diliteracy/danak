package org.onebillion.onecourse.feature.study.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.model.Unit
import org.onebillion.onecourse.feature.study.domain.usecase.*
import javax.inject.Inject

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val getSessionStudyUnits: GetSessionStudyUnits,
    private val getStudyUnitIndex: GetStudyUnitIndex,
    private val increaseAndGetStudyUnitIndex: IncreaseAndGetStudyUnitIndex,
    private val getSessionStarColors: GetSessionStarColors,
    private val setStudyWorkDayComplete: SetStudyWorkDayComplete,
    private val getLastCompletedStudyUnitStep: GetLastCompletedStudyUnitStep,
    private val advanceUserProgress: AdvanceUserProgress
) : ViewModel() {
    private val _sessionUnits = MutableStateFlow<List<Unit>?>(null)
    val sessionUnits = _sessionUnits.asStateFlow()

    private val _sessionStarColors = MutableStateFlow<List<Int>?>(null)

    private val _studyUiEvents = Channel<StudyUiEvents>()
    val studyUiEvents = _studyUiEvents.receiveAsFlow()

    fun startStudy(userId: Long, listId: Long, listUnitCountPerSession: Int) {
        viewModelScope.launch {
            when (val resource = getSessionStudyUnits(userId, listId, listUnitCountPerSession)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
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

            var currentStudyUnitIndex = 1
            when (val resource = getStudyUnitIndex(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorStartingStudy(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    currentStudyUnitIndex = resource.data!!
                }
            }

            when (val resource = getSessionStarColors(_sessionUnits.value!!.size)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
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

            _studyUiEvents.send(
                StudyUiEvents.StudyStarted(
                    _sessionUnits.value!!.size,
                    currentStudyUnitIndex,
                    _sessionStarColors.value!!.subList(0, currentStudyUnitIndex - 1)
                )
            )

            if (currentStudyUnitIndex > _sessionUnits.value!!.size) {
                setStudyWorkDayComplete(userId, listId)
                _studyUiEvents.send(StudyUiEvents.StudyCompleted)
                return@launch
            }

            _studyUiEvents.send(
                StudyUiEvents.ReadyForStudyUnit(
                    currentStudyUnitIndex,
                    _sessionUnits.value!!.size
                )
            )
        }
    }

    fun prepareStudyUnit(userId: Long, listId: Long, listUnitCountPerSession: Int) {
        viewModelScope.launch {
            var currentStudyUnitIndex = 1
            when (val resource = getStudyUnitIndex(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorPreparingNextStudyUnit(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    currentStudyUnitIndex = resource.data!!
                }
            }

            val unitIcon =
                getStudyUnitIconPath(_sessionUnits.value!![currentStudyUnitIndex - 1].icon)

            when (val resource = getLastCompletedStudyUnitStep(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorPreparingNextStudyUnit(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    when {
                        resource.data!! >= listUnitCountPerSession * 4 && currentStudyUnitIndex == 1 -> {
                            _studyUiEvents.send(
                                StudyUiEvents.FirstUnitOfTheDayForUserWithExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && currentStudyUnitIndex == 1 -> {
                            _studyUiEvents.send(
                                StudyUiEvents.FirstUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && currentStudyUnitIndex == 2 -> {
                            _studyUiEvents.send(
                                StudyUiEvents.SecondUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && currentStudyUnitIndex == 3 -> {
                            _studyUiEvents.send(
                                StudyUiEvents.ThirdUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        resource.data!! < listUnitCountPerSession * 4 && currentStudyUnitIndex == 4 -> {
                            _studyUiEvents.send(
                                StudyUiEvents.FourthUnitOfTheDayForUserWithoutExperience(unitIcon)
                            )
                        }
                        else -> {
                            _studyUiEvents.send(
                                StudyUiEvents.OtherUnitsOfTheDay(unitIcon)
                            )
                        }
                    }
                }
            }
        }
    }

    fun onUnitIconClick(userId: Long, listId: Long) {
        viewModelScope.launch {
            var currentStudyUnitIndex = 1
            when (val resource = getStudyUnitIndex(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorPreparingNextStudyUnit(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    currentStudyUnitIndex = resource.data!!
                }
            }

            val unit = _sessionUnits.value!![currentStudyUnitIndex - 1]

            _studyUiEvents.send(
                StudyUiEvents.ReadyForStartUnit(
                    unit.id,
                    _sessionStarColors.value!![currentStudyUnitIndex - 1]
                )
            )
        }
    }

    fun submitUserProgress(userId: Long, listId: Long) {
        viewModelScope.launch {
            var currentStudyUnitIndex = 1
            when (val resource = getStudyUnitIndex(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorPreparingNextStudyUnit(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    currentStudyUnitIndex = resource.data!!
                }
            }

            when (val resource = advanceUserProgress(userId, listId)) {
                is Resource.Error -> {
                    _studyUiEvents.send(
                        StudyUiEvents.ErrorSubmittingUserProgress(
                            resource.message ?: StringResource(R.string.error)
                        )
                    )
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _studyUiEvents.send(
                        StudyUiEvents.StudyUnitCompleted(
                            currentStudyUnitIndex - 1,
                            _sessionStarColors.value!![currentStudyUnitIndex - 1]
                        )
                    )
                    prepareNextStudyUnit(userId, listId)
                }
            }
        }
    }

    private suspend fun prepareNextStudyUnit(userId: Long, listId: Long) {
        var currentStudyUnitIndex = 1
        when (val resource = increaseAndGetStudyUnitIndex(userId, listId)) {
            is Resource.Error -> {
                _studyUiEvents.send(
                    StudyUiEvents.ErrorPreparingNextStudyUnit(
                        resource.message ?: StringResource(R.string.error)
                    )
                )
                return
            }
            is Resource.Loading -> {}
            is Resource.Success -> {
                currentStudyUnitIndex = resource.data!!
            }
        }

        _studyUiEvents.send(
            StudyUiEvents.ReadyForStudyUnit(
                currentStudyUnitIndex,
                _sessionUnits.value!!.size
            )
        )
    }

    private fun getStudyUnitIconPath(iconName: String): String {
        return "masterlists/community_fa/icons/$iconName.png"
    }

    sealed class StudyUiEvents {
        data class StudyStarted(
            val currentSessionUnitsCount: Int,
            val currentStudyUnitIndex: Int,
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