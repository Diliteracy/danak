package org.keepchildreninschool.danak.feature.asset_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.asset_management.domain.usecase.CheckOfflineInstallationAvailability
import org.keepchildreninschool.danak.feature.asset_management.domain.usecase.InstallAssetsOffline
import org.keepchildreninschool.danak.feature.asset_management.domain.usecase.InstallAssetsOnline
import org.keepchildreninschool.danak.feature.asset_management.domain.usecase.UpdateUnitsAndListsInDatabase
import javax.inject.Inject

@HiltViewModel
class AssetManagementViewModel @Inject constructor(
    private val checkOfflineInstallationAvailability: CheckOfflineInstallationAvailability,
    private val installAssetsOffline: InstallAssetsOffline,
    private val installAssetsOnline: InstallAssetsOnline,
    private val updateUnitsAndListsInDatabase: UpdateUnitsAndListsInDatabase
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _downloadProgress = MutableStateFlow(-1)
    val downloadProgress = _downloadProgress.asStateFlow()

    private val _totalFilesCount = MutableStateFlow(0)
    val totalFilesCount = _totalFilesCount.asStateFlow()

    private val _downloadedFilesCount = MutableStateFlow(0)
    val downloadedFilesCount = _downloadedFilesCount.asStateFlow()

    private val _retryButtonVisibility = MutableStateFlow(false)
    val retryButtonVisibility = _retryButtonVisibility.asStateFlow()

    private val _error = MutableStateFlow<StringResource?>(null)
    val error = _error.asStateFlow()

    private val _image = MutableStateFlow<Int?>(null)
    val image = _image.asStateFlow()

    private val images = listOf(
        R.drawable.loading_a,
        R.drawable.loading_b,
        R.drawable.loading_c,
        R.drawable.loading_d,
        R.drawable.loading_e,
        R.drawable.loading_f,
        R.drawable.loading_g,
        R.drawable.loading_h,
        R.drawable.loading_i,
        R.drawable.loading_j,
        R.drawable.loading_k,
        R.drawable.loading_l,
        R.drawable.loading_m,
        R.drawable.loading_n,
        R.drawable.loading_o,
        R.drawable.loading_p,
        R.drawable.loading_q,
        R.drawable.loading_r,
        R.drawable.loading_s,
        R.drawable.loading_t
    )
    private var imageJob: Job? = null

    private val _updatingDatabase = MutableStateFlow(false)
    val updatingDatabase = _updatingDatabase.asStateFlow()

    fun startAssetManager() {
        startImageSlider()
        _error.value = null
        _retryButtonVisibility.value = false
        viewModelScope.launch {
            when (val result = checkOfflineInstallationAvailability()) {
                is Resource.Error -> {
                    _uiEvents.send(UiEvents.OfflineInstallationNotAvailable)
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    if (result.data!!) {
                        _uiEvents.send(UiEvents.OfflineInstallationAvailable)
                    } else {
                        _uiEvents.send(UiEvents.OfflineInstallationNotAvailable)
                    }
                }
            }
        }
    }

    fun startOfflineInstallation() {
        installAssetsOffline().onEach {
            when (it) {
                is Resource.Error -> {
                    _error.value = it.message
                    _retryButtonVisibility.value = true
                    stopImageSlider()
                }
                is Resource.Loading -> {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _downloadProgress.value = it.data!!.progress
                    _totalFilesCount.value = it.data!!.totalItems
                    _downloadedFilesCount.value = it.data!!.doneItems
                }
                is Resource.Success -> {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun startOnlineInstallation() {
        installAssetsOnline().onEach {
            when (it) {
                is Resource.Error -> {
                    _error.value = it.message
                    _retryButtonVisibility.value = true
                    stopImageSlider()
                }
                is Resource.Loading -> {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _downloadProgress.value = it.data!!.progress
                    _totalFilesCount.value = it.data!!.totalItems
                    _downloadedFilesCount.value = it.data!!.doneItems
                }
                is Resource.Success -> {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                }
            }
        }.launchIn(viewModelScope)
    }

    fun updateDatabase() {
        updateUnitsAndListsInDatabase().onEach {
            when (it) {
                is Resource.Error -> {}
                is Resource.Loading -> {
                    _updatingDatabase.value = true
                }
                is Resource.Success -> {
                    _updatingDatabase.value = false
                    _uiEvents.send(UiEvents.InstallationFinished)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun startImageSlider() {
        imageJob = viewModelScope.launch {
            while (isActive) {
                _image.value = images.random()
                delay(10000)
            }
        }
    }

    private suspend fun stopImageSlider() {
        imageJob?.cancelAndJoin()
        _image.value = null
    }

    sealed class UiEvents {
        object OfflineInstallationAvailable : UiEvents()
        object OfflineInstallationNotAvailable : UiEvents()
        object AssetsInstallationFinishedSuccessfully : UiEvents()
        object InstallationFinished : UiEvents()
    }
}