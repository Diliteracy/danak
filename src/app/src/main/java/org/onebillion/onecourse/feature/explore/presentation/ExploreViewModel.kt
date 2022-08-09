package org.onebillion.onecourse.feature.explore.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.SessionData
import org.onebillion.onecourse.feature.explore.domain.model.Unit
import org.onebillion.onecourse.feature.explore.domain.usecase.GetExploreUnits
import org.onebillion.onecourse.feature.explore.domain.usecase.GetPagesCount
import org.onebillion.onecourse.feature.study.presentation.ReviewViewModel
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val stateHandle: SavedStateHandle,
    private val getPagesCount: GetPagesCount,
    private val getExploreUnits: GetExploreUnits
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _units = MutableStateFlow<List<Unit>>(emptyList())
    val units = _units.asStateFlow()

    private val _pageNumberLabel = MutableStateFlow("")
    val pageNumberLabel = _pageNumberLabel.asStateFlow().drop(1)

    private val _nextPageButtonVisibility = MutableStateFlow(false)
    val nextPageButtonVisibility = _nextPageButtonVisibility.asStateFlow().drop(1)

    private val _previousPageButtonVisibility = MutableStateFlow(false)
    val previousPageButtonVisibility = _previousPageButtonVisibility.asStateFlow().drop(1)

    private val pagesCount: Int
        get() {
            var result = 1
            runBlocking {
                val sessionData = stateHandle.get<SessionData>("sessionData")!!
                val listId = sessionData.activeList!!.id
                val unitsPerSession = sessionData.activeList!!.unitCountPerSession
                when (val resource = getPagesCount(listId, unitsPerSession)) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        result = resource.data!!
                    }
                }
            }
            return result
        }
    private val pageNumber = MutableStateFlow(1)

    fun exploreNextPage() {
        pageNumber.value += 1
        explorePage(pageNumber.value)
    }

    fun explorePreviousPage() {
        pageNumber.value -= 1
        explorePage(pageNumber.value)
    }

    fun explorePage(pageNumber: Int) {
        this.pageNumber.value = pageNumber

        _previousPageButtonVisibility.value = pageNumber != 1
        _nextPageButtonVisibility.value = pageNumber != pagesCount

        _pageNumberLabel.value = "صفحه‌ی $pageNumber از $pagesCount"

        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val listId = sessionData.activeList!!.id
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession

        viewModelScope.launch {
            when (val result = getExploreUnits(listId, pageNumber, unitsPerSession)) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    _units.value = result.data!!.map {
                        it.icon = getStudyUnitSmallIconPath(it.icon)
                        it
                    }
                }
            }
        }
    }

    fun onUnitIconClick(unitIndex: Int) {
        viewModelScope.launch {
            val unit = _units.value[unitIndex]

            _uiEvents.send(
                UiEvents.ReadyForStartUnit(
                    unit.id
                )
            )
        }
    }

    fun onPlayZoneBoxClick() {
        viewModelScope.launch {
            _uiEvents.send(UiEvents.ReadyForOpenPlayZone)
        }
    }

    private fun getStudyUnitSmallIconPath(iconName: String): String {
        return "masterlists/community_fa/icons/${iconName}_small.png"
    }

    sealed class UiEvents {
        data class ReadyForStartUnit(val unitId: String) : UiEvents()
        object ReadyForOpenPlayZone : UiEvents()
    }
}