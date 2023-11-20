package org.danakapp.danak.feature.mediaManager.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.core.asset.AssetUtils
import org.danakapp.danak.feature.mediaManager.domin.usecase.GetMediaList
import java.io.File
import javax.inject.Inject


@HiltViewModel
class MediaManagerViewModel @Inject constructor(
    private val getMediaList: GetMediaList
) : ViewModel() {

    private val _mediaList = Channel<List<File>>()
    val mediaList = _mediaList.receiveAsFlow()

    private val _events = Channel<AssetUtils.CopyFileState>()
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
            getMediaList.deleteFile(file).collect {

                when (it) {
                    is GetMediaList.State.Success -> {
                        _mediaList.send(it.files.orEmpty())
                    }
                    else -> {}
                }

            }

        }
    }

    fun copyFileToDownloadDirectory(file: File) {
        viewModelScope.launch {
            _events.send(getMediaList.copyFile(file))
        }

    }


}