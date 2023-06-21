package org.danakapp.danak.feature.in_app_update.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import org.danakapp.danak.feature.in_app_update.domain.usecase.PrepareUpdateApkFile
import org.danakapp.danak.feature.in_app_update.domain.usecase.SetReminderForAskToUpdateTomorrow
import java.io.File
import javax.inject.Inject

@HiltViewModel
class InAppUpdateViewModel @Inject constructor(
    private val prepareUpdateApkFile: PrepareUpdateApkFile,
    private val setReminderForAskToUpdateTomorrow: SetReminderForAskToUpdateTomorrow
) : ViewModel() {
    private val _uiEvent = Channel<UiEvents>()
    val uiEvents = _uiEvent.receiveAsFlow()

    private val _downloadingApkFileProgress = MutableStateFlow(-1)
    val downloadingApkFileProgress = _downloadingApkFileProgress.asStateFlow()

    fun prepareApkFile() {
        prepareUpdateApkFile().onEach {
            when (it) {
                is PrepareUpdateApkFile.State.DownloadInProgress -> {
                    _downloadingApkFileProgress.value = it.progressPercentage
                }
                is PrepareUpdateApkFile.State.ApkFileReady -> {
                    _uiEvent.send(UiEvents.ApkFileReadyToInstall(it.apkFile))
                }
                PrepareUpdateApkFile.State.UpdateUnavailable,
                is PrepareUpdateApkFile.State.Error -> {
                    _uiEvent.send(UiEvents.UpdateFailed)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun remindUpdateTomorrow() {
        setReminderForAskToUpdateTomorrow()
    }

    sealed class UiEvents {
        data class ApkFileReadyToInstall(val apkFile: File) : UiEvents()
        object UpdateFailed : UiEvents()
    }
}