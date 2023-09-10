package org.danakapp.danak.feature.night.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.night.domain.repository.NightRepository
import javax.inject.Inject

/**
 * Checks if the current time is within the night hours.
 *
 * This method retrieves the start and end hours of the night mode from the [ConfigManager] class.
 * It then calls the [DayHelper.isCurrentTimeBetweenDisallowHours] method to determine if the current time falls within the night hours.
 *
 * @return true if the current time is within the night hours, false otherwise.
 */
class IsCurrentTimeInNightHours @Inject constructor(
    private val logger: Logger,
    private val nightRepository: NightRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(
                nightRepository.isCurrentTimeInNightHours()
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_current_time_in_night_hours))
        }
    }
}