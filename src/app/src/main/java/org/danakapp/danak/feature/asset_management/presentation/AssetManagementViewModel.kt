package org.danakapp.danak.feature.asset_management.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import androidx.work.BackoffPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.asset_management.domain.usecase.CheckOfflineInstallationAvailability
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOffline
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOnline
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Represents a ViewModel for managing the assets installation process.
 * This ViewModel is responsible for starting, stopping, and managing the progress of assets installation,
 * both offline and online.
 *
 */

@HiltViewModel
class AssetManagementViewModel @Inject constructor(
    private val checkOfflineInstallationAvailability: CheckOfflineInstallationAvailability,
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

    /**
     * This method is responsible for starting the assets installation process. It first checks if offline installation is available or not.
     * If offline installation is available, it starts the installation process offline, otherwise it starts the installation process online.
     *
     * @return Nothing
     *
     * @throws Exception if offline installation is not available and online installation process fails
     */
    fun startAssetsInstallation() {
        viewModelScope.launch {
            when (checkOfflineInstallationAvailability()) {
                CheckOfflineInstallationAvailability.State.OfflineInstallationAvailable -> {
                    startOfflineInstallation()
                }
                CheckOfflineInstallationAvailability.State.OfflineInstallationUnAvailable,
                is CheckOfflineInstallationAvailability.State.Failed -> {
                    startOnlineInstallation()
                }
            }
        }
    }

    /**
     * This method is responsible for stopping the assets installation process by cancelling all work associated with the "Constants.ASSETS_INSTALLATION_WORKERS" tag.
     *
     * @return Nothing
     *
     * @throws Exception if an error occurred while cancelling the work associated with the "Constants.ASSETS_INSTALLATION_WORKERS" tag.
     */
    fun stopAssetsInstallation() {
        workManager.cancelAllWorkByTag(Constants.ASSETS_INSTALLATION_WORKERS)
    }

    /**
     * This method is responsible for starting the offline assets installation process. It cancels any ongoing online installation work,
     * enqueues a unique work request for offline installation, and updates the UI based on the work state and progress.
     * <p>
     * <b>Note:</b> Only one worker with the name "Constants.ASSETS_OFFLINE_INSTALLATION_WORKER" can exist at a time.
     * </p>
     *
     * @return Nothing
     *
     * @throws Exception if an error occurred while starting the offline assets installation process.
     */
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
                if (it.state == WorkInfo.State.SUCCEEDED) {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _stopButtonVisibility.value = false
                    _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                    return@onEach
                } else if (it.state == WorkInfo.State.CANCELLED) {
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
                        startImageSlider()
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

    /**
     * This method is responsible for starting the offline assets installation process. It cancels any ongoing online installation work,
     * enqueues a unique work request for offline installation, and updates the UI based on the work state and progress.
     * <p>
     * <b>Note:</b> Only one worker with the name "Constants.ASSETS_OFFLINE_INSTALLATION_WORKER" can exist at a time.
     * </p>
     *
     * @return Nothing
     *
     * @throws Exception if an error occurred while starting the offline assets installation process.
     */
    private fun startOnlineInstallation() {
        val onlineAssetsInstallationWorkRequest =
            OneTimeWorkRequest.Builder(OnlineAssetInstallationWorker::class.java)
                .addTag(Constants.ASSETS_INSTALLATION_WORKERS)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 10, TimeUnit.SECONDS)
                .build()

        workManager.enqueueUniqueWork(
            Constants.ASSETS_ONLINE_INSTALLATION_WORKER,
            ExistingWorkPolicy.REPLACE,
            onlineAssetsInstallationWorkRequest
        )

        // there is zero or one worker with this name at a time
        workManager.getWorkInfosForUniqueWorkLiveData(Constants.ASSETS_ONLINE_INSTALLATION_WORKER)
            .asFlow()
            .map { it.firstOrNull() }
            .filterNotNull()
            .onEach {
                if (it.state == WorkInfo.State.SUCCEEDED) {
                    _error.value = null
                    _retryButtonVisibility.value = false
                    _stopButtonVisibility.value = false
                    _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                    return@onEach
                } else if (it.state == WorkInfo.State.CANCELLED) {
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
                        startImageSlider()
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

    /**
     * This method starts the image slider, which randomly selects and displays images from a list with a delay of 10 seconds between each image.
     * @return void
     */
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

    /**
     * This method stops the image slider and cancels any ongoing job. It also sets the image value to null.
     * @return void
     */
    private suspend fun stopImageSlider() {
        imageJob?.cancelAndJoin()
        imageJob = null
        _image.value = null
    }

    sealed class UiEvents {
        object AssetsInstallationFinishedSuccessfully : UiEvents()
    }
}