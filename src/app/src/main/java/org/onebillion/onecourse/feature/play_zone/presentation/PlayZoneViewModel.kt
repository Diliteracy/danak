package org.onebillion.onecourse.feature.play_zone.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.keepchildreninschool.core.Resource
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.usecase.DeleteUserPlayZoneMedia
import org.onebillion.onecourse.feature.play_zone.domain.usecase.GetSessionPlayZoneUnits
import org.onebillion.onecourse.feature.play_zone.domain.usecase.GetUserPlayZoneMedia
import javax.inject.Inject

@HiltViewModel
class PlayZoneViewModel @Inject constructor(
    private val getSessionPlayZoneUnits: GetSessionPlayZoneUnits,
    private val getUserPlayZoneMedia: GetUserPlayZoneMedia,
    private val deleteUserPlayZoneMedia: DeleteUserPlayZoneMedia
) : ViewModel() {
    private val _playZoneUnits = MutableStateFlow<List<PlayZoneUnit>?>(null)
    val playZoneUnits = _playZoneUnits.asStateFlow()

    private val _playZoneMedias = MutableStateFlow<List<PlayZoneMedia>?>(null)
    val playZoneMedias = _playZoneMedias.asStateFlow()

    private val _uiEvents = Channel<PlayZoneUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun startPlayZone() {
        viewModelScope.launch {
            if (_playZoneUnits.value == null) {
                when (val resource = getSessionPlayZoneUnits()) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        _playZoneUnits.value = resource.data
                    }
                }
            }

            if (_playZoneMedias.value == null) {
                retrievePlayZoneMedia()
            }

            _uiEvents.send(
                PlayZoneUiEvents.ReadyToStart(
                    _playZoneUnits.value!!.map { getPlayZoneUnitIconPath(it.icon) },
                    _playZoneMedias.value!!.map { it.thumbnail },
                    _playZoneMedias.value!!.map { it.borderColor }
                )
            )
        }
    }

    fun onUnitButtonClick(unitIndex: Int) {
        viewModelScope.launch {
            val unit = _playZoneUnits.value!![unitIndex]
            if (unit.isLibrary) {
                _uiEvents.send(PlayZoneUiEvents.ReadyForOpenLibrary)
            } else {
                _uiEvents.send(
                    PlayZoneUiEvents.ReadyForStartUnit(unit.id)
                )
            }
        }
    }

    fun onMediaThumbnailClick(mediaIndex: Int) {
        viewModelScope.launch {
            val media = _playZoneMedias.value!![mediaIndex]
            _uiEvents.send(
                PlayZoneUiEvents.ReadyForPlayMedia(
                    media.type.toInt(),
                    media.toHashMap(),
                    mediaIndex
                )
            )
        }
    }

    fun prepareNewMedia() {
        viewModelScope.launch {
            retrievePlayZoneMedia()

            _uiEvents.send(
                PlayZoneUiEvents.NewMediaPrepared(
                    _playZoneMedias.value!![0].thumbnail,
                    _playZoneMedias.value!![0].borderColor
                )
            )
        }
    }

    fun deleteMedia(mediaIndex: Int) {
        viewModelScope.launch {
            deleteUserPlayZoneMedia(_playZoneMedias.value!![mediaIndex])

            retrievePlayZoneMedia()

            _uiEvents.send(
                PlayZoneUiEvents.MediaDeleted(mediaIndex)
            )
        }
    }

    private suspend fun retrievePlayZoneMedia() {
        when (val resource = getUserPlayZoneMedia()) {
            is Resource.Error -> {}
            is Resource.Loading -> {}
            is Resource.Success -> {
                _playZoneMedias.value = resource.data
            }
        }
    }

    private fun getPlayZoneUnitIconPath(iconName: String) =
        "masterlists/playzone_fa/icons/$iconName.png"

    sealed class PlayZoneUiEvents {
        data class ReadyToStart(
            val unitIcons: List<String>,
            val mediaThumbnails: List<String>,
            val mediaBorderColors: List<Int>
        ) : PlayZoneUiEvents()

        data class ReadyForStartUnit(
            val unitId: String
        ) : PlayZoneUiEvents()

        object ReadyForOpenLibrary : PlayZoneUiEvents()

        data class ReadyForPlayMedia(
            val mediaType: Int,
            val mediaDetail: HashMap<String, String>,
            val mediaIndex: Int
        ) : PlayZoneUiEvents()

        data class NewMediaPrepared(
            val thumbnail: String,
            val borderColor: Int
        ) : PlayZoneUiEvents()

        data class MediaDeleted(
            val mediaIndex: Int
        ) : PlayZoneUiEvents()
    }
}