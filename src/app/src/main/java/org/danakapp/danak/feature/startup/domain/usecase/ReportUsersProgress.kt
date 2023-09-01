package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

/**
 * This class represents a use case for reporting a user's progress to the progress monitoring repository.
 *
 * It implements the [Resource] interface and provides a method for invoking the use case.
 *
 * @param logger The logger for reporting errors.
 * @param progressMonitoringRepository The repository for reporting the user's progress.
 * @see Resource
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
     * @return A [Resource] object representing the result of the invocation.
     *         Returns [Resource.Success] with a null value if the progress is reported successfully.
     *         Returns [Resource.Error] with an error message if an error occurs during the reporting process.
     * @throws CancellationException if the invocation is cancelled.
     * @see ProgressMonitoringRepository
     * @see Resource
     */
    suspend operator fun invoke(deviceId: String): Resource<Unit?> {
        return try {
            progressMonitoringRepository.reportUsersProgress(deviceId)
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_reporting_users_progress))
        }
    }
}