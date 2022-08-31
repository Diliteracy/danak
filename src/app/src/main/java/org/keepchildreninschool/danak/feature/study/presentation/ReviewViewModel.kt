package org.keepchildreninschool.danak.feature.study.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.SessionData
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.study.domain.usecase.*
import org.keepchildreninschool.danak.feature.study.domain.model.Unit
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getSessionStudyUnits: GetSessionStudyUnits,
    private val getSessionStarColors: GetSessionStarColors,
    private val getTotalLevelCount: GetTotalLevelCount,
    private val getSessionLevelColors: GetSessionLevelColors,
    private val checkIfNewLevelReached: CheckIfNewLevelReached,
    private val getCurrentReachedLevel: GetCurrentReachedLevel,
    private val getReviewedUnitIndexes: GetReviewedUnitIndexes,
    private val setReviewedUnitIndex: SetReviewedUnitIndex
) : ViewModel() {
    private val _sessionUnits = MutableStateFlow<List<Unit>?>(null)
    val sessionUnits = _sessionUnits.asStateFlow()

    private val _sessionStarColors = MutableStateFlow<List<Int>?>(null)

    private val _uiEvents = Channel<ReviewUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun onUnitIconClick(unitIndex: Int) {
        viewModelScope.launch {
            val unit = _sessionUnits.value!![unitIndex]

            _uiEvents.send(
                ReviewUiEvents.ReadyForStartUnit(
                    unit.id,
                    _sessionStarColors.value!![unitIndex]
                )
            )
        }
    }

    fun startReview() {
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
                            ReviewUiEvents.ErrorStartingReview(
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
                            ReviewUiEvents.ErrorStartingReview(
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

            val unitIcons = arrayListOf<String>()
            _sessionUnits.value!!.map {
                unitIcons.add(getStudyUnitSmallIconPath(it.icon))
            }
            if (sessionState.get<Boolean>("withPresenter")!!) {
                val totalLevelCount = getTotalLevelCount(listId).data!!
                val isNewLevelReached = checkIfNewLevelReached(userId, listId).data!!
                val levelColors =
                    getSessionLevelColors(getCurrentReachedLevel(userId, listId).data!!).data!!

                _uiEvents.send(
                    ReviewUiEvents.ReadyForStartReviewWithPresenter(
                        _sessionStarColors.value!!,
                        unitIcons,
                        totalLevelCount,
                        levelColors,
                        isNewLevelReached
                    )
                )
            } else {
                val reviewedUnitIndexes = getReviewedUnitIndexes(userId, listId).data!!

                _uiEvents.send(
                    ReviewUiEvents.ReadyForStartReviewWithoutPresenter(
                        _sessionStarColors.value!!, unitIcons, reviewedUnitIndexes
                    )
                )
            }
        }
    }

    fun completeReviewUnit(unitId: String) {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        val listId = sessionData.activeList!!.id
        viewModelScope.launch {
            val unitIndex = _sessionUnits.value!!.indexOfFirst {
                it.id == unitId
            }
            setReviewedUnitIndex(userId, listId, unitIndex)

            _uiEvents.send(
                ReviewUiEvents.ReviewUnitCompleted(unitIndex, _sessionStarColors.value!![unitIndex])
            )
        }
    }

    fun onPlayZoneBoxClick() {
        viewModelScope.launch {
            _uiEvents.send(ReviewUiEvents.ReadyForOpenPlayZone)
        }
    }

    private fun getStudyUnitSmallIconPath(iconName: String): String {
        return "masterlists/community_fa/icons/${iconName}_small.png"
    }

    sealed class ReviewUiEvents {
        data class ReadyForStartReviewWithPresenter(
            val starColors: List<Int>,
            val unitIcons: List<String>,
            val totalLevelCount: Int,
            val levelColors: List<Int>,
            val isNewLevelReached: Boolean
        ) : ReviewUiEvents()

        data class ReadyForStartReviewWithoutPresenter(
            val starColors: List<Int>,
            val unitIcons: List<String>,
            val reviewedUnitIndexes: List<Int>
        ) : ReviewUiEvents()

        data class ErrorStartingReview(val errorMessage: StringResource) :
            ReviewUiEvents()

        data class ReadyForStartUnit(val unitId: String, val starColor: Int) :
            ReviewUiEvents()

        object ReadyForOpenPlayZone : ReviewUiEvents()

        data class ReviewUnitCompleted(val unitIndex: Int, val starColor: Int) : ReviewUiEvents()
    }
}