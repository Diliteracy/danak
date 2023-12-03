package org.danakapp.danak.feature.media_management.presentation

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.core.cache.PlayZoneMediaManager
import org.danakapp.danak.core.cache.PreferencesManager
import org.danakapp.danak.feature.media_management.domin.usecase.DeleteMediaItem
import org.danakapp.danak.feature.media_management.domin.usecase.FileState
import org.danakapp.danak.feature.media_management.domin.usecase.GetMediaList
import org.danakapp.danak.feature.media_management.domin.usecase.MoveMediaItem
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.model.toVideoMedia
import org.danakapp.danak.feature.play_zone.domain.usecase.DeleteUserPlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.usecase.GetSessionPlayZoneUnits
import org.danakapp.danak.feature.play_zone.domain.usecase.GetUserPlayZoneMedia
import java.io.File
import javax.inject.Inject

/**
MediaManagerViewModel is a ViewModel that provides data for the MediaManagerFragment.

@param mediaManagerRepository the MediaManagerRepository to use for retrieving media files
@param application the Application instance
@constructor creates a new MediaManagerViewModel instance with the specified MediaManagerRepository and Application instance
 **/
@HiltViewModel
class MediaManagerViewModel @Inject constructor(
    private val getMediaList: GetMediaList,
    private val deleteMediaItem: DeleteMediaItem,
    private val moveMediaItem: MoveMediaItem,
    private val sessionState: SavedStateHandle,
) : ViewModel() {

    private val _mediaList = Channel<List<File>>()
    val mediaList = _mediaList.receiveAsFlow()

    private val _error = Channel<String>()
    val error = _error.receiveAsFlow()

    private val _events = Channel<FileState>()
    val events = _events.receiveAsFlow()


    init {
        getUserMediaList()
    }

    private fun getUserMediaList() {
        viewModelScope.launch {
            getMediaList().collect {
                when (it) {
                    is GetMediaList.State.Success -> {
                        _mediaList.send(it.files.orEmpty())
                    }

                    else -> {
                        _mediaList.send(emptyList())
                    }
                }

            }

        }


    }

    fun deleteFile(file: File) {

        viewModelScope.launch {

            val sessionData = sessionState.get<SessionData>("sessionData")!!
            val userId = sessionData.activeUser!!.id

            deleteMediaItem(file, userId).collect {
                when (it) {
                    is DeleteMediaItem.State.Success -> {
                        _mediaList.send(it.files.orEmpty())
                    }

                    is DeleteMediaItem.State.Error -> {
                        _error.send(it.error)
                    }
                }

            }

        }
    }

    fun copyFileToDownloadDirectory(file: File) {
        viewModelScope.launch {
            moveMediaItem(file).collectLatest {
                _events.send(it)
            }
        }

    }


}