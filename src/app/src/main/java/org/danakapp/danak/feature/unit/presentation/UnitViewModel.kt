package org.danakapp.danak.feature.unit.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.unit.domain.model.Unit
import org.danakapp.danak.feature.unit.domain.usecase.GetDistinctPassedUnitsData
import org.danakapp.danak.feature.unit.domain.usecase.GetUnitDetail
import javax.inject.Inject

/**
 * This class represents a ViewModel for the unit screen of the application.
 *
 * The ViewModel is responsible for managing the business logic and state related to the unit screen.
 */
@HiltViewModel
class UnitViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getUnitDetail: GetUnitDetail,
    private val getDistinctPassedUnitsData: GetDistinctPassedUnitsData
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * This method prepares the unit for display by fetching its details.
     *
     * @param unitId The ID of the unit to prepare.
     */
    fun prepareUnit(unitId: String) {
        viewModelScope.launch {
            when (val result = getUnitDetail(unitId)) {
                is GetUnitDetail.State.Succeed -> {
                    val unit = result.unit
                    if (isUnitDiagnostics(unit.target)) {
                        val sessionData = sessionState.get<SessionData>("sessionData")!!
                        val userId = sessionData.activeUser!!.id
                        val listId = sessionData.activeList!!.id
                        when (val result = getDistinctPassedUnitsData(userId, listId)) {
                            is GetDistinctPassedUnitsData.State.PassedUnitsReady -> {
                                _uiEvents.send(
                                    UiEvents.ReadyToStartDiagnosticsUnit(
                                        unit,
                                        result.passedUnits
                                    )
                                )
                            }

                            is GetDistinctPassedUnitsData.State.Error -> {

                            }
                        }
                    } else {
                        _uiEvents.send(UiEvents.ReadyToStartUnit(unit))
                    }
                }

                is GetUnitDetail.State.Failed -> {}
            }
        }
    }

    private fun isUnitDiagnostics(target: String): Boolean {
        return target == "OC_DiagnosticsIntro"
    }

    sealed class UiEvents {
        data class ReadyToStartUnit(val unit: Unit) : UiEvents()
        data class ReadyToStartDiagnosticsUnit(
            val unit: Unit,
            val passedUnitsData: List<Map<String, String>>
        ) : UiEvents()
    }
}