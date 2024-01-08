package org.danakapp.danak.feature.study.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.study.domain.model.Unit
import org.danakapp.danak.feature.study.domain.usecase.CheckIfNewLevelReached
import org.danakapp.danak.feature.study.domain.usecase.GetCurrentReachedLevel
import org.danakapp.danak.feature.study.domain.usecase.GetReviewedUnitIndexes
import org.danakapp.danak.feature.study.domain.usecase.GetSessionLevelColors
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStarColors
import org.danakapp.danak.feature.study.domain.usecase.GetSessionStudyUnits
import org.danakapp.danak.feature.study.domain.usecase.GetTotalLevelCount
import org.danakapp.danak.feature.study.domain.usecase.SetReviewedUnitIndex
import javax.inject.Inject

/**
 * This class represents a ReviewViewModel in an Android application.
 * It is annotated with the [@HiltViewModel] annotation to enable dependency injection.
 *
 */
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

    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * This function is called when a unit icon is clicked. It retrieves the unit at the specified index from the list of session units and sends a UI event to indicate that the unit is ready to be started.
     *
     * @param unitIndex The index of the unit icon that was clicked.
     */
    fun onUnitIconClick(unitIndex: Int) {
        viewModelScope.launch {
            val unit = _sessionUnits.value!![unitIndex]

            _uiEvents.send(
                UiEvents.ReadyForStartUnit(
                    unit.id,
                    _sessionStarColors.value!![unitIndex]
                )
            )
        }
    }

    /**
     * This function is used to start a review session. It retrieves the session data, user ID,
     * list ID, and unit count per session. It then retrieves the session units and star colors.
     * If the presenter is included in the session, it retrieves the level count, checks if a new level has been
     * reached, and retrieves the level colors. It then sends a UI event to indicate that the
     * review session is ready to start.
     */
    fun startReview() {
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
                            UiEvents.ErrorStartingReview(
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
                            UiEvents.ErrorStartingReview(
                                R.string.error_get_session_star_colors
                            )
                        )
                        return@launch
                    }
                }
            }

            val unitIcons = arrayListOf<String>()
            _sessionUnits.value!!.map {
                unitIcons.add(getStudyUnitSmallIconPath(it.icon))
            }
            if (sessionState.get<Boolean>("withPresenter")!!) {
                val totalLevelCount = when (val result = getTotalLevelCount(listId)) {
                    is GetTotalLevelCount.State.Succeed -> {
                        result.totalLevelCount
                    }

                    is GetTotalLevelCount.State.Failed -> {
                        0
                    }
                }
                val isNewLevelReached = when (checkIfNewLevelReached(userId, listId)) {
                    CheckIfNewLevelReached.State.IsNewLevelReached -> {
                        true
                    }

                    is CheckIfNewLevelReached.State.Failed,
                    CheckIfNewLevelReached.State.IsNotNewLevelReached -> {
                        false
                    }
                }
                val currentReachedLevel =
                    when (val result = getCurrentReachedLevel(userId, listId)) {
                        is GetCurrentReachedLevel.State.Succeed -> {
                            result.reachedLevel
                        }

                        is GetCurrentReachedLevel.State.Failed -> {
                            0
                        }
                    }
                val levelColors = when (val result = getSessionLevelColors(currentReachedLevel)) {
                    is GetSessionLevelColors.State.Succeed -> {
                        result.levelColors
                    }

                    is GetSessionLevelColors.State.Failed -> {
                        emptyList()
                    }
                }

                _uiEvents.send(
                    UiEvents.ReadyForStartReviewWithPresenter(
                        _sessionStarColors.value!!,
                        unitIcons,
                        totalLevelCount,
                        levelColors,
                        isNewLevelReached
                    )
                )
            } else {
                val reviewedUnitIndexes =
                    when (val result = getReviewedUnitIndexes(userId, listId)) {
                        is GetReviewedUnitIndexes.State.Succeed -> {
                            result.unitIndexes
                        }

                        is GetReviewedUnitIndexes.State.Failed -> {
                            emptyList()
                        }
                    }

                _uiEvents.send(
                    UiEvents.ReadyForStartReviewWithoutPresenter(
                        _sessionStarColors.value!!, unitIcons, reviewedUnitIndexes
                    )
                )
            }
        }
    }

    /**
     * Completes the review unit with the given unitId.
     *
     * This method retrieves the session data from the session state and extracts the user ID and list ID from it.
     * It then launches a coroutine in the viewModelScope to perform the following actions:
     * 1. Find the index of the unit with the specified unitId in the list of session units.
     * 2. Calls the setReviewedUnitIndex method to update the reviewed unit index for the user and list.
     * 3. Sends a UI event indicating that the review unit has been completed, along with the unit index and the star color associated with it.
     *
     * @param unitId The ID of the unit to be completed.
     */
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
                UiEvents.ReviewUnitCompleted(unitIndex, _sessionStarColors.value!![unitIndex])
            )
        }
    }


    /**
     * Handles the click event on the Play Zone box.
     *
     * This method is called when the Play Zone box is clicked. It launches a coroutine in the viewModelScope
     * to send a UI event indicating that the app is ready to open the Play Zone.
     *
     */
    fun onPlayZoneBoxClick() {
        viewModelScope.launch {
            _uiEvents.send(UiEvents.ReadyForOpenPlayZone)
        }
    }


    /**
     * Retrieves the file path for the small icon of a study unit.
     *
     * This method takes an icon name as input and returns the file path for the corresponding small icon image.
     *
     * @param iconName The name of the icon.
     * @return The file path for the small icon image.
     *
     */
    private fun getStudyUnitSmallIconPath(iconName: String): String {
        return "masterlists/icons/${iconName}_small.png"
    }

    sealed class UiEvents {
        data class ReadyForStartReviewWithPresenter(
            val starColors: List<Int>,
            val unitIcons: List<String>,
            val totalLevelCount: Int,
            val levelColors: List<Int>,
            val isNewLevelReached: Boolean
        ) : UiEvents()

        data class ReadyForStartReviewWithoutPresenter(
            val starColors: List<Int>,
            val unitIcons: List<String>,
            val reviewedUnitIndexes: List<Int>
        ) : UiEvents()

        data class ErrorStartingReview(val errorMessageId: Int) :
            UiEvents()

        data class ReadyForStartUnit(val unitId: String, val starColor: Int) :
            UiEvents()

        object ReadyForOpenPlayZone : UiEvents()

        data class ReviewUnitCompleted(val unitIndex: Int, val starColor: Int) : UiEvents()
    }
}