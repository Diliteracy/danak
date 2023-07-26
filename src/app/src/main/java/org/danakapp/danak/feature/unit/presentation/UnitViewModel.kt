package org.danakapp.danak.feature.unit.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.unit.domain.usecase.GetUnitDetail
import org.danakapp.danak.feature.unit.domain.model.Unit
import javax.inject.Inject

/**
 * This method prepares the unit for display by fetching its details from the server.
 *
 * @param unitId The ID of the unit to prepare.
 *
 * @throws Exception If there is an error while fetching the unit details.
 */
@HiltViewModel
class UnitViewModel @Inject constructor(
    private val getUnitDetail: GetUnitDetail
) : ViewModel() {
    private val _unitUiEvents = Channel<UnitUiEvents>()
    val unitUiEvents = _unitUiEvents.receiveAsFlow()

    fun prepareUnit(unitId: String) {
        viewModelScope.launch {
            when (val resource = getUnitDetail(unitId)) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _unitUiEvents.send(UnitUiEvents.ReadyToStartUnit(resource.data!!))
                }
            }
        }
    }

    sealed class UnitUiEvents {
        data class ReadyToStartUnit(val unit: Unit) : UnitUiEvents()
    }
}