package org.danakapp.danak.feature.asset_management.presentation

import android.net.Uri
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
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.danakapp.danak.R
import org.danakapp.danak.core.Constants
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOffline
import org.danakapp.danak.feature.asset_management.domain.usecase.InstallAssetsOnline
import org.danakapp.danak.feature.asset_management.domain.usecase.SetOfflineAssetsZipFile
import java.net.URI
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
    private val setOfflineAssetsZipFile: SetOfflineAssetsZipFile,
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

    private val _isRetryOnlineInstallationButtonEnabled = MutableStateFlow(false)
    val isRetryOnlineInstallationButtonEnabled =
        _isRetryOnlineInstallationButtonEnabled.asStateFlow()

    private val _isStopButtonEnabled = MutableStateFlow(false)
    val isStopButtonEnabled = _isStopButtonEnabled.asStateFlow()

    private val _isOfflineInstallationButtonEnabled = MutableStateFlow(false)
    val isOfflineInstallationButtonEnabled = _isOfflineInstallationButtonEnabled.asStateFlow()

    private val _message = MutableStateFlow(R.string.checking_necessary_asset_files)
    val message = _message.asStateFlow()

    private val _error = MutableStateFlow<Error?>(null)
    val error = _error.asStateFlow()

    private val _fact = MutableStateFlow<String?>(null)
    val fact = _fact.asStateFlow()

    private val facts = mutableListOf<String>()
    private var factJob: Job? = null

    private var onlineInstallationListenerJob: Job? = null
    private var offlineInstallationListenerJob: Job? = null
    private var offlineInstallationCheckerJob: Job? = null

    /**
     * Populates facts to show while assets installation is running.
     *
     * @param localFacts facts that are stored in app.
     */
    fun populateFacts(localFacts: List<String>) {
        // TODO: get facts from server if available
        facts.addAll(localFacts)
    }

    /**
     * This method is responsible for stopping the assets installation process
     * by cancelling all asset installation works.
     */
    fun stopAssetsInstallation() {
        workManager.cancelAllWorkByTag(Constants.ASSETS_INSTALLATION_WORKERS)
    }

    /**
     * This method is responsible for starting assets installation.
     */
    fun startAssetsInstallation() {
        startOnlineInstallation()
    }

    /**
     * This method is responsible for starting the offline assets installation process.
     * It cancels ongoing online installation worker if there is any.
     *
     * @param zipFileUri The uri of the zip file that contains assets.
     */
    fun startOfflineInstallation(zipFileUri: Uri) {
        stopAssetsInstallation()

        offlineInstallationCheckerJob = viewModelScope.launch {
            tearDownOnlineInstallationListener()
            tearDownOfflineInstallationListener()

            setOfflineAssetsZipFile(URI.create(zipFileUri.toString()))
                .collectLatest {
                    ensureActive()
                    when (it) {
                        SetOfflineAssetsZipFile.State.Loading -> {
                            _error.value = null
                            _message.value = R.string.checking_necessary_asset_files
                            _isRetryOnlineInstallationButtonEnabled.value = false
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = false
                            _installationProgress.value = -1f
                            _totalAssetsSize.value = 0
                            _installedAssetsSize.value = 0
                            startFactSlider()
                        }

                        SetOfflineAssetsZipFile.State.ZipFileSetSuccessfully -> {
                            val offlineAssetsInstallationWorkRequest =
                                OneTimeWorkRequest.Builder(OfflineAssetInstallationWorker::class.java)
                                    .addTag(Constants.ASSETS_INSTALLATION_WORKERS)
                                    .build()

                            workManager.enqueueUniqueWork(
                                Constants.ASSETS_OFFLINE_INSTALLATION_WORKER,
                                ExistingWorkPolicy.REPLACE,
                                offlineAssetsInstallationWorkRequest
                            )

                            setUpOfflineInstallationListener()
                        }

                        SetOfflineAssetsZipFile.State.ZipFileChecksumMismatched -> {
                            _error.value = Error.OfflineZipFileMismatched
                            _isRetryOnlineInstallationButtonEnabled.value = true
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = true
                            stopFactSlider()
                        }

                        is SetOfflineAssetsZipFile.State.Failed -> {
                            _error.value = Error.Failed(null)
                            _isRetryOnlineInstallationButtonEnabled.value = true
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = true
                            stopFactSlider()
                        }
                    }
                }
        }
    }

    /**
     * This method is responsible for starting the online assets installation process.
     * It cancels any ongoing installation work, enqueues a unique work request for
     * online installation.
     */
    fun startOnlineInstallation() {
        stopAssetsInstallation()

        viewModelScope.launch {
            tearDownOnlineInstallationListener()
            tearDownOfflineInstallationListener()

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

            setUpOnlineInstallationListener()
        }
    }

    /**
     * Sets up listener for updating ui based on online installation worker.
     */
    private fun setUpOnlineInstallationListener() {
        // there is zero or one worker with this name at a time
        onlineInstallationListenerJob = viewModelScope.launch {
            workManager.getWorkInfosForUniqueWorkLiveData(Constants.ASSETS_ONLINE_INSTALLATION_WORKER)
                .asFlow()
                .map { it.firstOrNull() }
                .filterNotNull()
                .collectLatest {
                    ensureActive()

                    if (it.state == WorkInfo.State.SUCCEEDED) {
                        _error.value = null
                        _isRetryOnlineInstallationButtonEnabled.value = false
                        _isStopButtonEnabled.value = false
                        _isOfflineInstallationButtonEnabled.value = false
                        _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                        return@collectLatest
                    } else if (it.state == WorkInfo.State.CANCELLED) {
                        _error.value = Error.Stopped
                        _isStopButtonEnabled.value = false
                        _isRetryOnlineInstallationButtonEnabled.value = true
                        _isOfflineInstallationButtonEnabled.value = true
                        stopFactSlider()
                        return@collectLatest
                    }

                    when (it.progress.getString("state")) {
                        InstallAssetsOnline.State.Preparing::class.simpleName -> {
                            _error.value = null
                            _message.value = R.string.checking_necessary_asset_files
                            _isRetryOnlineInstallationButtonEnabled.value = false
                            _isStopButtonEnabled.value = true
                            _isOfflineInstallationButtonEnabled.value = true
                            _installationProgress.value = -1f
                            _totalAssetsSize.value = 0
                            _installedAssetsSize.value = 0
                            startFactSlider()
                        }

                        InstallAssetsOnline.State.Installing::class.simpleName -> {
                            val totalAssetsSize = it.progress.getLong("totalAssetsSize", 0)
                            val installedAssetsSize = it.progress.getLong("installedAssetsSize", 0)
                            _error.value = null
                            _message.value = R.string.installing_assets_online
                            _isRetryOnlineInstallationButtonEnabled.value = false
                            _isStopButtonEnabled.value = true
                            _isOfflineInstallationButtonEnabled.value = true
                            _installationProgress.value =
                                installedAssetsSize * 100f / totalAssetsSize
                            _totalAssetsSize.value = totalAssetsSize / 1024 / 1024
                            _installedAssetsSize.value = installedAssetsSize / 1024 / 1024
                            startFactSlider()
                        }

                        InstallAssetsOnline.State.Failed::class.simpleName -> {
                            val errorMessage = it.progress.getString("errorMessage")
                            _error.value = Error.Failed(errorMessage)
                            _isRetryOnlineInstallationButtonEnabled.value = true
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = true
                            stopFactSlider()
                        }
                    }
                }
        }
    }

    /**
     * Sets up listener for updating ui based on online installation worker.
     */
    private fun setUpOfflineInstallationListener() {
        // there is zero or one worker with this name at a time
        offlineInstallationListenerJob = viewModelScope.launch {
            workManager.getWorkInfosForUniqueWorkLiveData(Constants.ASSETS_OFFLINE_INSTALLATION_WORKER)
                .asFlow()
                .map { it.firstOrNull() }
                .filterNotNull()
                .collectLatest {
                    ensureActive()

                    if (it.state == WorkInfo.State.SUCCEEDED) {
                        _error.value = null
                        _isRetryOnlineInstallationButtonEnabled.value = false
                        _isStopButtonEnabled.value = false
                        _isOfflineInstallationButtonEnabled.value = false
                        _uiEvents.send(UiEvents.AssetsInstallationFinishedSuccessfully)
                        return@collectLatest
                    } else if (it.state == WorkInfo.State.CANCELLED) {
                        _error.value = Error.Stopped
                        _isStopButtonEnabled.value = false
                        _isRetryOnlineInstallationButtonEnabled.value = true
                        _isOfflineInstallationButtonEnabled.value = true
                        stopFactSlider()
                        return@collectLatest
                    }

                    when (it.progress.getString("state")) {
                        InstallAssetsOffline.State.Preparing::class.simpleName -> {
                            _error.value = null
                            _message.value = R.string.checking_necessary_asset_files
                            _isRetryOnlineInstallationButtonEnabled.value = false
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = false
                            _installationProgress.value = -1f
                            _totalAssetsSize.value = 0
                            _installedAssetsSize.value = 0
                            startFactSlider()
                        }

                        InstallAssetsOffline.State.Installing::class.simpleName -> {
                            val totalAssetsSize = it.progress.getLong("totalAssetsSize", 0)
                            val installedAssetsSize = it.progress.getLong("installedAssetsSize", 0)
                            _error.value = null
                            _message.value = R.string.installing_assets_offline
                            _isRetryOnlineInstallationButtonEnabled.value = false
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = false
                            _installationProgress.value =
                                installedAssetsSize * 100f / totalAssetsSize
                            _totalAssetsSize.value = totalAssetsSize / 1024 / 1024
                            _installedAssetsSize.value = installedAssetsSize / 1024 / 1024
                            startFactSlider()
                        }

                        InstallAssetsOffline.State.Failed::class.simpleName -> {
                            val errorMessage = it.progress.getString("errorMessage")
                            _error.value = Error.Failed(errorMessage)
                            _isRetryOnlineInstallationButtonEnabled.value = true
                            _isStopButtonEnabled.value = false
                            _isOfflineInstallationButtonEnabled.value = true
                            stopFactSlider()
                        }
                    }
                }
        }
    }

    /**
     * Tears down listener for updating ui based on online installation worker.
     */
    private suspend fun tearDownOnlineInstallationListener() {
        onlineInstallationListenerJob?.cancelAndJoin()
        onlineInstallationListenerJob = null
    }

    /**
     * Tears down listener for updating ui based on offline installation worker.
     */
    private suspend fun tearDownOfflineInstallationListener() {
        offlineInstallationListenerJob?.cancelAndJoin()
        offlineInstallationListenerJob = null

        offlineInstallationCheckerJob?.cancelAndJoin()
        offlineInstallationCheckerJob = null
    }

    /**
     * This method starts the fact slider, which randomly selects and displays facts from
     * a list with a delay of 10 seconds between each fact.
     */
    private fun startFactSlider() {
        if (factJob != null) {
            return
        }
        factJob = viewModelScope.launch {
            while (isActive) {
                _fact.value = facts.random()
                delay(10000)
            }
        }
    }

    /**
     * This method stops the fact slider and cancels any ongoing job.
     * It also sets the fact value to null.
     */
    private suspend fun stopFactSlider() {
        factJob?.cancelAndJoin()
        factJob = null
        _fact.value = null
    }

    sealed class UiEvents {
        object AssetsInstallationFinishedSuccessfully : UiEvents()
    }

    sealed class Error {
        object Stopped : Error()
        object OfflineZipFileMismatched : Error()
        data class Failed(val errorMessage: String?) : Error()
    }
}