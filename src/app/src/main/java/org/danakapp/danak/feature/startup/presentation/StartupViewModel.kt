package org.danakapp.danak.feature.startup.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.Constants
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.SessionData
import org.danakapp.danak.feature.about_us.domain.usecase.ShouldShowAboutUs
import org.danakapp.danak.feature.asset_management.domain.usecase.CheckAssetsAvailability
import org.danakapp.danak.feature.list_management.domain.model.toSessionDataList
import org.danakapp.danak.feature.list_management.domain.usecase.GetActiveStudyList
import org.danakapp.danak.feature.list_management.domain.usecase.IsActiveListCompleted
import org.danakapp.danak.feature.night.domain.usecase.IsCurrentTimeInNightHours
import org.danakapp.danak.feature.startup.domain.usecase.ShouldAskForNewUpdate
import org.danakapp.danak.feature.startup.domain.usecase.ShouldUpdateListsAndUnitsInDatabase
import org.danakapp.danak.feature.study.domain.usecase.CheckIfStudyWorkDayIsComplete
import org.danakapp.danak.feature.user_management.data.toSessionDataUser
import org.danakapp.danak.feature.user_management.domain.usecase.GetActiveUser
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val getActiveStudyList: GetActiveStudyList,
    private val getActiveUser: GetActiveUser,
    private val checkIfStudyWorkDayIsComplete: CheckIfStudyWorkDayIsComplete,
    private val isCurrentTimeInNightHours: IsCurrentTimeInNightHours,
    private val shouldShowAboutUs: ShouldShowAboutUs,
    private val checkAssetsAvailability: CheckAssetsAvailability,
    private val isActiveListCompleted: IsActiveListCompleted,
    private val shouldUpdateListsAndUnitsInDatabase: ShouldUpdateListsAndUnitsInDatabase,
    private val shouldAskForNewUpdate: ShouldAskForNewUpdate,
    private val workManager: WorkManager
) : ViewModel() {
    private val _uiEvents = Channel<StartupUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    fun retrieveSessionData(isNightModeEnable: Boolean) {
        var sessionData = SessionData()

        viewModelScope.launch {
            if (
                shouldAskForNewUpdate(BuildConfig.VERSION_CODE) ==
                ShouldAskForNewUpdate.State.ShouldAskForNewUpdate
            ) {
                // stop assets installation process because a new version is ready to install
                workManager.cancelAllWorkByTag(Constants.ASSETS_INSTALLATION_WORKERS)
                _uiEvents.send(StartupUiEvents.NewUpdateIsAvailable)
                return@launch
            }
            when (val assetsResource = checkAssetsAvailability()) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(isAllAssetsAvailable = false)
                    _uiEvents.send(StartupUiEvents.AssetsNotComplete(sessionData))
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    val isAssetsAvailable = assetsResource.data!!
                    sessionData = sessionData.copy(isAllAssetsAvailable = isAssetsAvailable)
                    if (!isAssetsAvailable) {
                        _uiEvents.send(StartupUiEvents.AssetsNotComplete(sessionData))
                        return@launch
                    }
                }
            }
            when (shouldUpdateListsAndUnitsInDatabase()) {
                ShouldUpdateListsAndUnitsInDatabase.State.ShouldUpdateDatabase,
                is ShouldUpdateListsAndUnitsInDatabase.State.CheckingFailed -> {
                    _uiEvents.send(StartupUiEvents.DatabaseNeedsUpdating(sessionData))
                    return@launch
                }
                ShouldUpdateListsAndUnitsInDatabase.State.ShouldNotUpdateDatabase -> {
                }
            }
            when (val userResource = getActiveUser()) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(activeUser = null)
                    _uiEvents.send(StartupUiEvents.ActiveUserNotFound(sessionData))
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    sessionData = sessionData.copy(
                        activeUser = userResource.data!!.toSessionDataUser()
                    )
                }
            }
            when (val listResource = getActiveStudyList(sessionData.activeUser!!.id)) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(activeList = null)
                    _uiEvents.send(StartupUiEvents.ActiveListNotFound(sessionData))
                    return@launch
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    sessionData = sessionData.copy(
                        activeList = listResource.data!!.toSessionDataList()
                    )
                }
            }
            if (isNightModeEnable) {
                when (val nightHourResource = isCurrentTimeInNightHours()) {
                    is Resource.Error -> {}
                    is Resource.Loading -> {}
                    is Resource.Success -> {
                        if (nightHourResource.data!!) {
                            _uiEvents.send(
                                StartupUiEvents.ItIsNightTime(sessionData)
                            )
                            return@launch
                        }
                    }
                }
            }
            when (val shouldShowAboutUsResource = shouldShowAboutUs()) {
                is Resource.Error -> {}
                is Resource.Loading -> {}
                is Resource.Success -> {
                    if (shouldShowAboutUsResource.data!!) {
                        _uiEvents.send(StartupUiEvents.AboutUsDoesNotAlreadyShown(sessionData))
                        return@launch
                    }
                }
            }
            when (val checkWorkDayResource = checkIfStudyWorkDayIsComplete(
                sessionData.activeUser!!.id,
                sessionData.activeList!!.id
            )) {
                is Resource.Error -> {
                    sessionData = sessionData.copy(
                        isWorkDayCompleted = false
                    )
                    _uiEvents.send(StartupUiEvents.StudyWorkDayIsNotComplete(sessionData))
                }
                is Resource.Loading -> {}
                is Resource.Success -> {
                    sessionData = sessionData.copy(
                        isWorkDayCompleted = checkWorkDayResource.data!!
                    )
                    if (sessionData.isWorkDayCompleted) {
                        _uiEvents.send(StartupUiEvents.StudyWorkDayIsComplete(sessionData))
                    } else {
                        when (val isActiveListCompletedResource =
                            isActiveListCompleted(sessionData.activeUser!!.id)) {
                            is Resource.Error -> {
                                sessionData = sessionData.copy(activeList = null)
                                _uiEvents.send(StartupUiEvents.ActiveListNotFound(sessionData))
                                return@launch
                            }
                            is Resource.Loading -> {}
                            is Resource.Success -> {
                                if (isActiveListCompletedResource.data!!) {
                                    sessionData = sessionData.copy(activeList = null)
                                    _uiEvents.send(StartupUiEvents.ActiveListNotFound(sessionData))
                                    return@launch
                                }
                            }
                        }
                        _uiEvents.send(StartupUiEvents.StudyWorkDayIsNotComplete(sessionData))
                    }
                }
            }
        }
    }

    fun startProgressReportWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val progressReportWorkRequest = PeriodicWorkRequest.Builder(
            ProgressReportWorker::class.java,
            30,
            TimeUnit.MINUTES
        ).setConstraints(constraints).build()

        workManager.enqueueUniquePeriodicWork(
            Constants.PROGRESS_REPORT_WORKER,
            ExistingPeriodicWorkPolicy.KEEP,
            progressReportWorkRequest
        )
    }

    fun startInAppUpdateWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val inAppUpdateWorkerRequest = PeriodicWorkRequest.Builder(
            InAppUpdateWorker::class.java,
            1,
            TimeUnit.DAYS
        ).setConstraints(constraints).build()

        workManager.enqueueUniquePeriodicWork(
            Constants.IN_APP_UPDATE_WORKER,
            ExistingPeriodicWorkPolicy.KEEP,
            inAppUpdateWorkerRequest
        )
    }

    sealed class StartupUiEvents {
        data class AssetsNotComplete(val sessionData: SessionData) : StartupUiEvents()

        data class DatabaseNeedsUpdating(val sessionData: SessionData) : StartupUiEvents()

        data class ActiveUserNotFound(val sessionData: SessionData) : StartupUiEvents()

        data class ActiveListNotFound(val sessionData: SessionData) : StartupUiEvents()

        data class ItIsNightTime(val sessionData: SessionData) : StartupUiEvents()

        data class AboutUsDoesNotAlreadyShown(val sessionData: SessionData) : StartupUiEvents()

        data class StudyWorkDayIsComplete(val sessionData: SessionData) :
            StartupUiEvents()

        data class StudyWorkDayIsNotComplete(val sessionData: SessionData) :
            StartupUiEvents()

        object NewUpdateIsAvailable : StartupUiEvents()
    }
}