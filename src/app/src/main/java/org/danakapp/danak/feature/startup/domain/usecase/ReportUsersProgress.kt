package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.ProgressMonitoringRepository
import javax.inject.Inject

class ReportUsersProgress @Inject constructor(
    private val logger: Logger,
    private val progressMonitoringRepository: ProgressMonitoringRepository
) {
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