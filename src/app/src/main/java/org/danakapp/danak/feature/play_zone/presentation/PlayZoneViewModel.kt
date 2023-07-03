package org.danakapp.danak.feature.play_zone.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.usecase.DeleteUserPlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.usecase.GetSessionPlayZoneUnits
import org.danakapp.danak.feature.play_zone.domain.usecase.GetUserPlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.usecase.SaveUserPlayZoneMedia
import javax.inject.Inject

/**
 * This class represents a ViewModel for the play zone screen.
 *
 * It is annotated with [@HiltViewModel] for dependency injection.
 *
 * The ViewModel is responsible for managing the business logic and state related to the play zone screen.
 *
 * @see ViewModel
 * @see HiltViewModel
 */
@HiltViewModel
class PlayZoneViewModel @Inject constructor(
    private val sessionState: SavedStateHandle,
    private val getSessionPlayZoneUnits: GetSessionPlayZoneUnits,
    private val getUserPlayZoneMedia: GetUserPlayZoneMedia,
    private val deleteUserPlayZoneMedia: DeleteUserPlayZoneMedia,
    private val saveUserPlayZoneMedia: SaveUserPlayZoneMedia
) : ViewModel() {
    private val _playZoneUnits = MutableStateFlow<List<PlayZoneUnit>?>(null)
    val playZoneUnits = _playZoneUnits.asStateFlow()

    private val _playZoneMedias = MutableStateFlow<List<PlayZoneMedia>?>(null)
    val playZoneMedias = _playZoneMedias.asStateFlow()

    private val _uiEvents = Channel<PlayZoneUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    /**
     * Starts the play zone.
     *
     * This method is responsible for initializing and preparing the play zone before starting it.
     * It retrieves the necessary data and sends UI events to indicate the readiness to start.
     *
     * The method uses coroutines and the [viewModelScope] to perform asynchronous operations.
     *
     * @see kotlinx.coroutines.launch
     * @see viewModelScope
     */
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

    /**
     * Handles the button click event for a play zone unit.
     *
     * This method is called when a play zone unit button is clicked.
     * It retrieves the selected unit and sends the appropriate UI event based on its type.
     *
     * The method uses coroutines and the [viewModelScope] to perform asynchronous operations.
     *
     * @param unitIndex The index of the selected play zone unit.
     * @see kotlinx.coroutines.launch
     * @see viewModelScope
     */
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

    /**
     * Handles the click event for a media thumbnail.
     *
     * This method is called when a media thumbnail is clicked in the play zone.
     * It retrieves the selected media and sends a UI event to indicate readiness to play the media.
     *
     * The method uses coroutines and the [viewModelScope] to perform asynchronous operations.
     *
     * @param mediaIndex The index of the selected media thumbnail.
     * @see kotlinx.coroutines.launch
     * @see viewModelScope
     */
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

    /**
     * Saves a new media to the play zone.
     *
     * This method is responsible for saving a new media to the play zone.
     * It retrieves the necessary session data, saves the media, retrieves the updated play zone media,
     * and sends a UI event to indicate the successful saving of the new media.
     *
     * The method uses coroutines and the [viewModelScope] to perform asynchronous operations.
     *
     * @param mediaData The data of the new media to be saved.
     * @see kotlinx.coroutines.launch
     * @see viewModelScope
     */
    fun saveNewMedia(mediaData: String) {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        viewModelScope.launch {
            saveUserPlayZoneMedia(userId, mediaData)

            retrievePlayZoneMedia()

            _uiEvents.send(
                PlayZoneUiEvents.NewMediaSaved(
                    _playZoneMedias.value!![0].thumbnail,
                    _playZoneMedias.value!![0].borderColor
                )
            )
        }
    }

    /**
     * Deletes a media from the play zone.
     *
     * This method is responsible for deleting a media from the play zone.
     * It retrieves the necessary session data, deletes the media for the user, retrieves the updated play zone media,
     * and sends a UI event to indicate the successful deletion of the media.
     *
     * The method uses coroutines and the [viewModelScope] to perform asynchronous operations.
     *
     * @param mediaIndex The index of the media to be deleted.
     * @see kotlinx.coroutines.launch
     * @see viewModelScope
     */
    fun deleteMedia(mediaIndex: Int) {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        viewModelScope.launch {
            deleteUserPlayZoneMedia(userId, _playZoneMedias.value!![mediaIndex])

            retrievePlayZoneMedia()

            _uiEvents.send(
                PlayZoneUiEvents.MediaDeleted(mediaIndex)
            )
        }
    }

    /**
     * Retrieves the play zone media for the active user.
     *
     * This method is responsible for retrieving the play zone media for the active user.
     * It retrieves the necessary session data, calls the appropriate API or method to retrieve the media,
     * and updates the [_playZoneMedias] value with the retrieved data.
     *
     * The method is marked as private and suspend, indicating that it should only be called within the class
     * and that it can be suspended during execution.
     *
     * @see kotlinx.coroutines.Dispatchers
     * @see kotlinx.coroutines.withContext
     */
    private suspend fun retrievePlayZoneMedia() {
        val sessionData = sessionState.get<SessionData>("sessionData")!!
        val userId = sessionData.activeUser!!.id
        when (val resource = getUserPlayZoneMedia(userId)) {
            is Resource.Error -> {}
            is Resource.Loading -> {}
            is Resource.Success -> {
                _playZoneMedias.value = resource.data
            }
        }
    }

    /**
     * Retrieves the path of the play zone unit icon.
     *
     * This method returns the path of the play zone unit icon based on the provided icon name.
     * The path is constructed by appending the icon name to the base path.
     *
     * @param iconName The name of the play zone unit icon.
     * @return The path of the play zone unit icon.
     */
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

        data class NewMediaSaved(
            val thumbnail: String,
            val borderColor: Int
        ) : PlayZoneUiEvents()

        data class MediaDeleted(
            val mediaIndex: Int
        ) : PlayZoneUiEvents()
    }
}