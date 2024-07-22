package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

/**
 * This class represents a use case for reporting a user's progress to the progress monitoring repository.
 *
 * @param logger The logger for reporting errors.
 * @param progressMonitoringRepository The repository for reporting the user's progress.
 */
class ReportUsersProgress @Inject constructor(
    private val logger: Logger,
    private val progressMonitoringRepository: ProgressMonitoringRepository
) {

    /**
     * Invokes the use case to report a user's progress.
     *
     * This method calls the [ProgressMonitoringRepository.reportUsersProgress] method to report the user's progress using the specified device ID.
     *
     * @param deviceId The device ID of the user.
     * @return State object representing the result of the invocation.
     */
    suspend operator fun invoke(deviceId: String): State {
        return try {
            val reportResult = progressMonitoringRepository.reportUsersProgress(deviceId)
            progressMonitoringRepository.updateLocalDatabase(reportResult)
            val serverAssignedDeviceId = reportResult.deviceUniversalId ?: -1

            if (progressMonitoringRepository.getUnsyncedDiagnosticsActivityCount() > 0) {
                val reportDiagnosticsActivityResult =
                    progressMonitoringRepository.reportUsersDiagnosticsActivity(deviceId)

                withContext(NonCancellable) {
                    progressMonitoringRepository.setSyncTimestampForDiagnosticsActivities(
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
            State.Succeed
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}