package org.danakapp.danak.feature.explore.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.explore.domain.model.Unit
import org.danakapp.danak.feature.explore.domain.usecase.GetExploreUnits
import org.danakapp.danak.feature.explore.domain.usecase.GetPagesCount
import org.danakapp.danak.feature.explore.domain.usecase.SearchUnitsById
import org.danakapp.danak.feature.explore.domain.usecase.SearchUnitsByTarget
import javax.inject.Inject
import kotlin.math.ceil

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
    private val getExploreUnits: GetExploreUnits,
    private val searchUnitsById: SearchUnitsById,
    private val searchUnitsByTarget: SearchUnitsByTarget
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _units = MutableStateFlow<List<Unit>>(emptyList())
    val units = _units.asStateFlow()

    private val _nextPageButtonVisibility = MutableStateFlow(false)
    val nextPageButtonVisibility = _nextPageButtonVisibility.asStateFlow().drop(1)

    private val _previousPageButtonVisibility = MutableStateFlow(false)
    val previousPageButtonVisibility = _previousPageButtonVisibility.asStateFlow().drop(1)

    private val _pagesCount = MutableStateFlow<Int?>(null)
    val pagesCount = _pagesCount.asStateFlow()

    private val _pageNumber = MutableStateFlow(1)
    val pageNumber = _pageNumber.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    private val _selectedSearchOption = MutableStateFlow(SearchOption.SEARCH_BY_UNIT_ID)

    private val _searchResults = MutableStateFlow(emptyList<Int>())

    private val _currentSearchResultIndex = MutableStateFlow(0)

    private val _currentFoundUnitIndexInPage = MutableStateFlow(-1)
    val currentFoundUnitIndexInPage = _currentFoundUnitIndexInPage.asStateFlow()

    val nextSearchResultButtonEnabledness =
        _searchResults.combine(_currentSearchResultIndex) { results, index ->
            index < results.size - 1
        }

    val previousSearchResultButtonEnabledness =
        _searchResults.combine(_currentSearchResultIndex) { results, index ->
            index > 0 && results.isNotEmpty()
        }

    init {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val listId = sessionData.activeList!!.id
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession
        viewModelScope.launch {
            when (val result = getPagesCount(listId, unitsPerSession)) {
                is GetPagesCount.State.Succeed -> {
                    _pagesCount.value = result.pageCount
                }

                is GetPagesCount.State.Failed -> {}
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchOption(option: SearchOption) {
        _selectedSearchOption.value = option
    }

    /**
     * Explores the page that user changed to.
     *
     * @param newPageNumber The page number that user selected.
     */
    fun newPageNumberSelected(newPageNumber: Int) {
        resetSearch()
        explorePage(newPageNumber)
    }

    /**
     * Increases the page number and explores the next page for lazy loading.
     *
     * This method increments the page number by 1 and then calls the explorePage() method with the updated page number.
     */
    fun exploreNextPage() {
        this._pageNumber.value += 1
        resetSearch()
        explorePage(this._pageNumber.value)
    }

    /**
     * Decreases the page number and explores the previous page for lazy loading.
     *
     * This method decrements the page number by 1 and then calls the explorePage() method with the updated page number.
     */
    fun explorePreviousPage() {
        this._pageNumber.value -= 1
        resetSearch()
        explorePage(this._pageNumber.value)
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
        this._pageNumber.value = pageNumber

        _previousPageButtonVisibility.value = pageNumber != 1
        _nextPageButtonVisibility.value = pageNumber != _pagesCount.value

        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val listId = sessionData.activeList!!.id
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession

        viewModelScope.launch {
            when (val result = getExploreUnits(listId, pageNumber, unitsPerSession)) {
                is GetExploreUnits.State.Succeed -> {
                    _units.value = result.units.map {
                        it.icon = getStudyUnitSmallIconPath(it.icon)
                        it
                    }
                }

                is GetExploreUnits.State.Failed -> {}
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
                    unit.id,
                    unit.stepInList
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
     * Searches for units.
     */
    fun searchForUnits() {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val listId = sessionData.activeList!!.id

        viewModelScope.launch {
            when (_selectedSearchOption.value) {
                SearchOption.SEARCH_BY_UNIT_ID -> {
                    when (val result = searchUnitsById(listId, _searchQuery.value.trim())) {
                        is SearchUnitsById.State.UnitFound -> {
                            unitsFound(result.foundUnitsSteps)
                        }

                        SearchUnitsById.State.UnitNotFound,
                        is SearchUnitsById.State.Failed -> {
                            resetSearch()
                        }
                    }
                }

                SearchOption.SEARCH_BY_UNIT_TARGET -> {
                    when (val result = searchUnitsByTarget(listId, _searchQuery.value.trim())) {
                        is SearchUnitsByTarget.State.UnitFound -> {
                            unitsFound(result.foundUnitsSteps)
                        }

                        SearchUnitsByTarget.State.UnitNotFound,
                        is SearchUnitsByTarget.State.Failed -> {
                            resetSearch()
                        }
                    }
                }
            }
        }
    }

    /**
     * Explores the page of the next result found for search query.
     */
    fun goToNextResult() {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession

        if (_currentSearchResultIndex.value < _searchResults.value.size - 1) {
            _currentSearchResultIndex.value += 1
            val searchResult = _searchResults.value[_currentSearchResultIndex.value]

            _currentFoundUnitIndexInPage.value = (searchResult % unitsPerSession) - 1
            val page = ceil(searchResult.toFloat() / unitsPerSession.toFloat()).toInt()
            explorePage(page)
        }
    }

    /**
     * Explores the page of the previous result found for search query.
     */
    fun goToPreviousResult() {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession

        if (_currentSearchResultIndex.value > 0 && _searchResults.value.isNotEmpty()) {
            _currentSearchResultIndex.value -= 1
            val searchResult = _searchResults.value[_currentSearchResultIndex.value]

            _currentFoundUnitIndexInPage.value = (searchResult % unitsPerSession) - 1
            val page = ceil(searchResult.toFloat() / unitsPerSession.toFloat()).toInt()
            explorePage(page)
        }
    }

    /**
     * Updates search variables to show found units.
     */
    private fun unitsFound(foundUnitsSteps: List<Int>) {
        val sessionData = stateHandle.get<SessionData>("sessionData")!!
        val unitsPerSession = sessionData.activeList!!.unitCountPerSession

        _searchResults.value = foundUnitsSteps
        _currentSearchResultIndex.value = 0

        val searchResult = _searchResults.value[_currentSearchResultIndex.value]

        _currentFoundUnitIndexInPage.value = (searchResult % unitsPerSession) - 1
        val page = ceil(searchResult.toFloat() / unitsPerSession.toFloat()).toInt()
        explorePage(page)
    }

    /**
     * Resets search variables.
     */
    private fun resetSearch() {
        _currentFoundUnitIndexInPage.value = -1
        _searchResults.value = emptyList()
        _currentSearchResultIndex.value = 0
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
        return "masterlists/icons/${iconName}_small.png"
    }

    sealed class UiEvents {
        data class ReadyForStartUnit(val unitId: String, val unitStepInList: Int) : UiEvents()
        object ReadyForOpenPlayZone : UiEvents()
    }

    enum class SearchOption {
        SEARCH_BY_UNIT_ID,
        SEARCH_BY_UNIT_TARGET
    }
}