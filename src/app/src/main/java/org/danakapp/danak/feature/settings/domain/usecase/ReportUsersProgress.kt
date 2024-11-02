package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * This class represents a use case for reporting users' progress.
 *
 * @param logger The logger instance used for error reporting.
 * @param userListRepository The repository for accessing user List data.
 */
class ReportUsersProgress @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Reports users' progress for the specified device.
     *
     * This method reports users' progress by calling the [reportUsersProgress] method of the [SettingsRepository].
     *
     * @param deviceId The ID of the device for which to report users' progress.
     * @return A Flow of State indicating the result of the reporting process.
     */
    operator fun invoke(deviceId: String) = flow {
        try {
            val reportResult = userListRepository.reportUsersProgress(deviceId)
            userListRepository.updateLocalDatabase(reportResult)
            val serverAssignedDeviceId = reportResult.deviceUniversalId ?: -1

            if (userListRepository.getUnsyncedDiagnosticsActivityCount() > 0) {
                val reportDiagnosticsActivityResult =
                    userListRepository.reportUsersDiagnosticsActivity(deviceId)

                withContext(NonCancellable) {
                    userListRepository.setSyncTimestampForDiagnosticsActivities(
                        reportDiagnosticsActivityResult
                    )
                }
            }

            logger.reportEvent(
                "Progress Report",
                mapOf(
                    "Device Id Assign By Server" to serverAssignedDeviceId,
                    "Android Id" to reportResult.androidId,
                    "Full Result" to reportResult.toString()
                )
            )
            emit(State.Succeed)
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.Failed(e))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.Failed(e))
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}