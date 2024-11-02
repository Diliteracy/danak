package org.danakapp.danak.feature.in_app_update.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import org.danakapp.danak.feature.in_app_update.domain.usecase.PrepareUpdateApkFile
import org.danakapp.danak.feature.in_app_update.domain.usecase.SetReminderForAskToUpdateTomorrow
import java.io.File
import javax.inject.Inject

/**
 * This class represents a ViewModel for handling in-app updates.
 * It is annotated with [HiltViewModel] for dependency injection.
 *
 * The ViewModel is responsible for managing the business logic and state related to in-app updates.
 * It provides methods to prepare the APK file for update, handle the update process, and set reminders for updates.
 *
 * @see ViewModel
 * @see HiltViewModel
 */
@HiltViewModel
class InAppUpdateViewModel @Inject constructor(
    private val prepareUpdateApkFile: PrepareUpdateApkFile,
    private val setReminderForAskToUpdateTomorrow: SetReminderForAskToUpdateTomorrow
) : ViewModel() {
    private val _uiEvent = Channel<UiEvents>()
    val uiEvents = _uiEvent.receiveAsFlow()

    private val _downloadingApkFileProgress = MutableStateFlow(-1)
    val downloadingApkFileProgress = _downloadingApkFileProgress.asStateFlow()

    private var downloadJob: Job? = null

    /**
     * Prepares the APK file for update.
     *
     * This method prepares the APK file for update by communicating with the [PrepareUpdateApkFile] class.
     * It updates the progress of the downloading APK file and sends UI events based on the state of the update process.
     *
     * @see PrepareUpdateApkFile
     * @see UiEvents
     */
    fun prepareApkFile() {
        if (downloadJob != null) {
            return
        }
        downloadJob = prepareUpdateApkFile().onEach {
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