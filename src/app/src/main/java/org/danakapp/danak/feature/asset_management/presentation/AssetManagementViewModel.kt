package org.danakapp.danak.feature.asset_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import androidx.work.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.asset_management.domain.usecase.CheckOfflineInstallationAvailability
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOffline
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOnline
import org.danakapp.danak.feature.asset_management.domain.usecase.UpdateUnitsAndListsInDatabase
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class AssetManagementViewModel @Inject constructor(
    private val checkOfflineInstallationAvailability: CheckOfflineInstallationAvailability,
    private val updateUnitsAndListsInDatabase: UpdateUnitsAndListsInDatabase,
    private val workManager: WorkManager
) : ViewModel() {
    private val _uiEvents = Channel<UiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _installationProgress = MutableStateFlow(-1f)
    val installationProgress = _installationProgress.asStateFlow()

    private val _totalAssetsSize = MutableStateFlow(0L)
    val totalAssetsSize = _totalAssetsSize.asStateFlow()

    private val _installedAssetsSize = MutableStateFlow(0L)
    val installedAssetsSize = _installedAssetsSize.asStateFlow()

    private val _retryButtonVisibility = MutableStateFlow(false)
    val retryButtonVisibility = _retryButtonVisibility.asStateFlow()

    private val _stopButtonVisibility = MutableStateFlow(false)
    val stopButtonVisibility = _stopButtonVisibility.asStateFlow()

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

    private val _isDatabaseBeingUpdated = MutableStateFlow(false)
    val isDatabaseBeingUpdated = _isDatabaseBeingUpdated.asStateFlow()

    fun startAssetsInstallation() {
        viewModelScope.launch {
            when (checkOfflineInstallationAvailability()) {
                CheckOfflineInstallationAvailability.State.OfflineInstallationAvailable -> {
                    startOfflineInstallation()
                }
                CheckOfflineInstallationAvailability.State.OfflineInstallationUnAvailable,
                is CheckOfflineInstallationAvailability.State.CheckingFailed -> {
                    startOnlineInstallation()
                }
            }
        }
    }

    fun stopAssetsInstallation() {
        workManager.cancelAllWorkByTag(Constants.ASSETS_INSTALLATION_WORKERS)
    }

    fun updateDatabase() {
        updateUnitsAndListsInDatabase().onEach {
            when (it) {
                is Resource.Error -> {}
                is Resource.Loading -> {
                    _isDatabaseBeingUpdated.value = true
                }
                is Resource.Success -> {
                    _isDatabaseBeingUpdated.value = false
                    _uiEvents.send(UiEvents.UpdatingDatabaseFinishedSuccessfully)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun startOfflineInstallation() {
        workManager.cancelUniqueWork(Constants.ASSETS_ONLINE_INSTALLATION_WORKER)

        val offlineAssetsInstallationWorkRequest =
            OneTimeWorkRequest.Builder(OfflineAssetInstallationWorker::class.java)
                .addTag(Constants.ASSETS_INSTALLATION_WORKERS)
                .build()

        workManager.enqueueUniqueWork(
            Constants.ASSETS_OFFLINE_INSTALLATION_WORKER,
            ExistingWorkPolicy.KEEP,
            offlineAssetsInstallationWorkRequest
        )

        // there is zero or one worker with this name at a time
        workManager.getWorkInfosForUniqueWorkLiveData(Constants.ASSETS_OFFLINE_INSTALLATION_WORKER)
            .asFlow()
            .map { it.firstOrNull() }
            .filterNotNull()
            .onEach {
                if (it.state == WorkInfo.State.CANCELLED) {
                    _error.value = StringResource(R.string.assets_installation_stopped)
                    _stopButtonVisibility.value = false
                    _retryButtonVisibility.value = true
                    stopImageSlider()
                    return@onEach
                }
                when (it.progress.getString("state")) {
                    InstallAssetsOffline.State.Preparing::class.simpleName -> {
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = true
                        _installationProgress.value = -1f
                        _totalAssetsSize.value = 0
                        _installedAssetsSize.value = 0
                        startImageSlider()
                    }
                    InstallAssetsOffline.State.Installing::class.simpleName -> {
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = true
                        _installationProgress.value = it.progress.getFloat("progressPercentage", 0f)
                        _totalAssetsSize.value = 0
                        _installedAssetsSize.value = 0
                    }
                    InstallAssetsOffline.State.Completed::class.simpleName -> {
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = false
                        _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                    }
                    InstallAssetsOffline.State.Failed::class.simpleName -> {
                        val errorMessage = it.progress.getString("errorMessage")
                        _error.value = if (errorMessage != null) {
                            StringResource(R.string.custom, errorMessage)
                        } else {
                            StringResource(R.string.error_install_assets)
                        }
                        _retryButtonVisibility.value = true
                        _stopButtonVisibility.value = false
                        stopImageSlider()
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun startOnlineInstallation() {
        val onlineAssetsInstallationWorkRequest =
            OneTimeWorkRequest.Builder(OnlineAssetInstallationWorker::class.java)
                .addTag(Constants.ASSETS_INSTALLATION_WORKERS)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
                .build()

        workManager.enqueueUniqueWork(
            Constants.ASSETS_ONLINE_INSTALLATION_WORKER,
            ExistingWorkPolicy.KEEP,
            onlineAssetsInstallationWorkRequest
        )

        // there is zero or one worker with this name at a time
        workManager.getWorkInfosForUniqueWorkLiveData(Constants.ASSETS_ONLINE_INSTALLATION_WORKER)
            .asFlow()
            .map { it.firstOrNull() }
            .filterNotNull()
            .onEach {
                if (it.state == WorkInfo.State.CANCELLED) {
                    _error.value = StringResource(R.string.assets_installation_stopped)
                    _stopButtonVisibility.value = false
                    _retryButtonVisibility.value = true
                    stopImageSlider()
                    return@onEach
                }
                when (it.progress.getString("state")) {
                    InstallAssetsOnline.State.Preparing::class.simpleName -> {
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = true
                        _installationProgress.value = -1f
                        _totalAssetsSize.value = 0
                        _installedAssetsSize.value = 0
                        startImageSlider()
                    }
                    InstallAssetsOnline.State.Installing::class.simpleName -> {
                        val totalAssetsSize = it.progress.getLong("totalAssetsSize", 0)
                        val installedAssetsSize = it.progress.getLong("installedAssetsSize", 0)
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = true
                        _installationProgress.value = installedAssetsSize * 100f / totalAssetsSize
                        _totalAssetsSize.value = totalAssetsSize / 1024 / 1024
                        _installedAssetsSize.value = installedAssetsSize / 1024 / 1024
                    }
                    InstallAssetsOnline.State.Completed::class.simpleName -> {
                        _error.value = null
                        _retryButtonVisibility.value = false
                        _stopButtonVisibility.value = false
                        _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                    }
                    InstallAssetsOnline.State.Failed::class.simpleName -> {
                        val errorMessage = it.progress.getString("errorMessage")
                        _error.value = if (errorMessage != null) {
                            StringResource(R.string.custom, errorMessage)
                        } else {
                            StringResource(R.string.error_install_assets)
                        }
                        _retryButtonVisibility.value = true
                        _stopButtonVisibility.value = false
                        stopImageSlider()
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun startImageSlider() {
        if (imageJob != null) {
            return
        }
        imageJob = viewModelScope.launch {
            while (isActive) {
                _image.value = images.random()
                delay(10000)
            }
        }
    }

    private suspend fun stopImageSlider() {
        imageJob?.cancelAndJoin()
        imageJob = null
        _image.value = null
    }

    sealed class UiEvents {
        object AssetsInstallationFinishedSuccessfully : UiEvents()
        object UpdatingDatabaseFinishedSuccessfully : UiEvents()
    }
}