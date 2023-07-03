package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

/**
 * This class represents a use case for reporting users' progress.
 *
 * It is responsible for reporting users' progress by invoking the [SettingsRepository]'s [reportUsersProgress] method.
 * The class is designed to be used as a function call, taking a device ID as a parameter.
 *
 * @param logger The logger instance used for error reporting.
 * @param settingsRepository The repository for accessing settings data.
 * @see Logger
 * @see SettingsRepository
 */
class ReportUsersProgress @Inject constructor(
    private val logger: Logger,
    private val settingsRepository: SettingsRepository
) {

    /**
     * Reports users' progress for the specified device.
     *
     * This method reports users' progress by calling the [reportUsersProgress] method of the [SettingsRepository].
     * It emits a [Resource.Success] with a null value if the reporting is successful.
     * If an exception occurs during the reporting process, it logs the error using the [logger] and emits a [Resource.Error] with an error message.
     *
     * The method returns a [Flow] of [Resource] to allow for asynchronous processing.
     *
     * @param deviceId The ID of the device for which to report users' progress.
     * @return A [Flow] of [Resource] indicating the result of the reporting process.
     * @see Resource
     * @see Flow
     */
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