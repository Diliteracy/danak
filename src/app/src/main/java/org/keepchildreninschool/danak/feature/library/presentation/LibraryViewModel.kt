package org.keepchildreninschool.danak.feature.library.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.feature.library.domain.usecase.GetSessionLibraryUnits
import org.keepchildreninschool.danak.feature.library.domain.model.Unit
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getSessionLibraryUnits: GetSessionLibraryUnits
) : ViewModel() {
    private val _libraryUnits = MutableStateFlow<List<List<Unit>>?>(null)

    private val _uiEvents = Channel<LibraryUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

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

    fun onUnitClick(level: Int, iconIndex: Int) {
        viewModelScope.launch {
            _uiEvents.send(
                LibraryUiEvents.ReadyForStartUnit(
                    _libraryUnits.value!![level - 1][iconIndex].id
                )
            )
        }
    }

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