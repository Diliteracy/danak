package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class ReportUsersProgress @Inject constructor(
    private val logger: Logger,
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(deviceId: String) = flow<Resource<Unit?>> {
        try {
            settingsRepository.reportUsersProgress(deviceId)
            emit(Resource.Success(null))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_reporting_users_progress)))
        }
    }
}