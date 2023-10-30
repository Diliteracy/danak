package org.danakapp.danak.feature.startup.presentation

import android.util.Log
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
import org.danakapp.danak.feature.startup.domain.usecase.GetCorrectTime
import org.danakapp.danak.feature.study.domain.usecase.CheckIfStudyWorkDayIsComplete
import org.danakapp.danak.feature.user_management.data.toSessionDataUser
import org.danakapp.danak.feature.user_management.domain.usecase.GetActiveUser
import java.util.Date
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * This class represents a ViewModel for the startup screen of the application.
 *
 * It is annotated with [HiltViewModel] for dependency injection using Hilt.
 *
 * The ViewModel is responsible for managing the business logic and state related to the startup screen.
 *
 * @see HiltViewModel
 */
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
    private val timeCheck: GetCorrectTime,
    private val workManager: WorkManager
) : ViewModel() {
    private val _uiEvents = Channel<StartupUiEvents>()
    val uiEvents = _uiEvents.receiveAsFlow()

    private val _shouldDisplayTimeDialog = Channel<Boolean>()
    val shouldDisplayTimeDialog = _shouldDisplayTimeDialog.receiveAsFlow()


    init {
        retrieveCorrectTime()
    }


    /**
     * This is a private function called "retrieveCorrectTime" that retrieves the correct time for the default time zone and
     * updates the state of the view model accordingly.
     * The function uses the "viewModelScope.launch" coroutine builder to launch a new coroutine.
     * It then calls the "timeCheck" function with the ID of the default time zone and waits for the result.
    If the result is a "GetCorrectTime.State.Success" object,the function calculates the difference between the current system time and
    the server timestamp (in seconds) and checks if it is within 5 minutes. If it is,
    the function sends a message to the view model to display the time. If not,
    the function sends a message to the view model to display a dialog to set the time.
    If the result is a "GetCorrectTime.State.Error" object, the function does nothing.
     */
    private fun retrieveCorrectTime() {
        viewModelScope.launch {

            when (val timeState = timeCheck.invoke(TimeZone.getDefault().id)) {

                is GetCorrectTime.State.Success -> {
                    val fiveMin = 1000 * 60 * 5
                    val differ = (Date().time.div(1000) - (timeState.correctTime?.unixtime ?: 0))

                    if (differ < fiveMin && differ > -fiveMin)  //server timestamp is within 5 minutes of current system time
                        _shouldDisplayTimeDialog.send(false)
                    else
                        _shouldDisplayTimeDialog.send(true)

                }

                is GetCorrectTime.State.Error -> {}
            }
        }
    }

    /**
     * This function retrieves session data based on various conditions and sends appropriate events.
     *
     * @param isNightModeEnable A boolean parameter which indicates if the night mode is enabled or not.
     *
     * The function performs the following operations in order:
     * - Checks for new update availability. If a new update is available, it cancels all work by tag and sends a `NewUpdateIsAvailable` event.
     * - Checks assets availability. If all assets are not available, it sends an `AssetsNotComplete` event.
     * - Checks if the database needs to be updated. If it does, it sends a `DatabaseNeedsUpdating` event.
     * - Retrieves the active user. If no active user is found, it sends an `ActiveUserNotFound` event.
     * - Retrieves the active study list. If no active list is found, it sends an `ActiveListNotFound` event.
     * - If night mode is enabled, checks if the current time is within night hours. If it is, it sends an `ItIsNightTime` event.
     * - Checks if the about us section should be shown. If it should, it sends an `AboutUsDoesNotAlreadyShown` event.
     * - Checks if the study work day is complete. If it is, it sends a `StudyWorkDayIsComplete` event. If not, it checks if the active list is completed. If the active list is completed, it sends an `ActiveListNotFound` event. Otherwise, it sends a `StudyWorkDayIsNotComplete` event.
     */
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

    /**
     * Starts the progress report worker.
     * This method creates a [Constraints] object that specifies the required network type to be connected.
     * It then creates a [PeriodicWorkRequest] object for the [ProgressReportWorker] class, with a repeat interval of 30 minutes.
     * The [Constraints] object is set as the constraints for the work request.
     * Finally, the work request is enqueued with a unique tag and the existing periodic work policy is set to KEEP.
     */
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

    /**
     * Starts the in-app update worker.
     * This method creates a [Constraints] object that specifies the required network type to be connected.
     * It then creates a [PeriodicWorkRequest] object for the [InAppUpdateWorker] class, with a repeat interval of 1 day.
     * The [Constraints] object is set as the constraints for the work request.
     * Finally, the work request is enqueued with a unique tag and the existing periodic work policy is set to KEEP.
     */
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

    fun getTestState() = StartupUiEvents.NewUpdateIsAvailable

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