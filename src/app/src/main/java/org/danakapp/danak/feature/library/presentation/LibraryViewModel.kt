package org.danakapp.danak.feature.library.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.feature.library.domain.usecase.GetSessionLibraryUnits
import org.danakapp.danak.feature.library.domain.model.Unit
import javax.inject.Inject

/**
 * Represents a ViewModel class for the library.
 * This class is responsible for handling the data and business logic related to the library.
 * It is constructed using dependency injection with the help of Inject.
 *
 * @see Inject
 */
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getSessionLibraryUnits: GetSessionLibraryUnits
) : ViewModel() {
    private val _libraryUnits = MutableStateFlow<List<List<Unit>>?>(null)

    private val _uiEvents = Channel<LibraryUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * Represents a section of code responsible for initializing and preparing the library UI.
     * This code is executed within a coroutine scope.
     *
     */
    fun startLibrary() {
        viewModelScope.launch {
            if (_libraryUnits.value == null) {
                when (val resource = getSessionLibraryUnits()) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _libraryUnits.value = resource.data
                    }
                }
            }

            _uiEvents.send(
                LibraryUiEvents.LibraryReady(
                    _libraryUnits.value!![0].map { getLibraryUnitIconPath(it.icon) },
                    _libraryUnits.value!![1].map { getLibraryUnitIconPath(it.icon) },
                    _libraryUnits.value!![2].map { getLibraryUnitIconPath(it.icon) }
                )
            )
        }
    }

    /**
     * Represents a function that handles the click event on a library unit.
     * This function is executed within a coroutine scope.
     *
     * @param level The level of the library unit.
     * @param iconIndex The index of the icon within the library unit.
     */
    fun onUnitClick(level: Int, iconIndex: Int) {
        viewModelScope.launch {
            _uiEvents.send(
                LibraryUiEvents.ReadyForStartUnit(
                    _libraryUnits.value!![level - 1][iconIndex].id
                )
            )
        }
    }

    /**
     * Retrieves the path of the library unit icon.
     *
     * @param iconName The name of the icon.
     * @return The path of the library unit icon.
     */
    private fun getLibraryUnitIconPath(iconName: String) =
        "masterlists/library_fa/icons/${iconName}_small.png"

    sealed class LibraryUiEvents {
        data class LibraryReady(
            val levelOneUnitIcons: List<String>,
            val levelTwoUnitIcons: List<String>,
            val levelThreeUnitIcons: List<String>
        ) : LibraryUiEvents()

        data class ReadyForStartUnit(
            val unitId: String
        ) : LibraryUiEvents()
    }
}