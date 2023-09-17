package org.danakapp.danak.feature.explore.presentation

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
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.explore.domain.usecase.GetExploreUnits
import org.danakapp.danak.feature.explore.domain.usecase.GetPagesCount
import org.danakapp.danak.feature.explore.domain.model.Unit
import javax.inject.Inject

/**
 * A ViewModel class for the Explore feature.
 *
 * This ViewModel is responsible for managing the data and business logic related to the Explore feature.
 * It is annotated with @HiltViewModel to enable dependency injection using Hilt.
 *
 * @see ViewModel
 * @see HiltViewModel
 */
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

    /**
     * Increases the page number and explores the next page for lazy loading.
     *
     * This method increments the page number by 1 and then calls the explorePage() method with the updated page number.
     */
    fun exploreNextPage() {
        pageNumber.value += 1
        explorePage(pageNumber.value)
    }

    /**
     * Decreases the page number and explores the previous page for lazy loading.
     *
     * This method decrements the page number by 1 and then calls the explorePage() method with the updated page number.
     */
    fun explorePreviousPage() {
        pageNumber.value -= 1
        explorePage(pageNumber.value)
    }

    /**
     * Explores a specific page of content.
     *
     * This method is responsible for exploring the content of a specific page.
     * It updates the page number, visibility of previous and next page buttons,
     * and sets the page number label accordingly.
     * It also retrieves the explore units from the server and updates the units live data.
     *
     * @param pageNumber The page number to explore.
     */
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


    /**
     * Handles the click event on a unit icon.
     *
     * This method is responsible for performing actions when a unit icon is clicked.
     * It retrieves the unit at the specified index from the units live data,
     * and sends a UI event to indicate that the application is ready to start the unit.
     *
     * @param unitIndex The index of the unit icon that was clicked.
     */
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

    /**
     * Handles the click event on the play zone box.
     *
     * This method is responsible for performing actions when the play zone box is clicked.
     * It sends a UI event to indicate that the application is ready to open the play zone.
     */
    fun onPlayZoneBoxClick() {
        viewModelScope.launch {
            _uiEvents.send(UiEvents.ReadyForOpenPlayZone)
        }
    }

    /**
     * Retrieves the path for the small study unit icon.
     *
     * This method is responsible for constructing the path for the small study unit icon
     * based on the given icon name.
     *
     * @param iconName The name of the icon.
     * @return The path for the small study unit icon.
     */
    private fun getStudyUnitSmallIconPath(iconName: String): String {
        return "masterlists/community_fa/icons/${iconName}_small.png"
    }

    sealed class UiEvents {
        data class ReadyForStartUnit(val unitId: String) : UiEvents()
        object ReadyForOpenPlayZone : UiEvents()
    }
}