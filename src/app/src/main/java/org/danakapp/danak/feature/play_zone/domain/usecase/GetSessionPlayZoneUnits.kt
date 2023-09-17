package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.model.toPlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

/**
 * This class represents a use case for retrieving session play zone units.
 *
 * It is responsible for invoking the retrieval of session play zone units through the [PlayZoneRepository].
 *
 * @param logger The logger instance used for reporting errors.
 * @param playZoneRepository The repository instance for accessing play zone data.
 * @see Logger
 * @see PlayZoneRepository
 */
class GetSessionPlayZoneUnits @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {

    /**
     * Retrieves session to play zone units.
     *
     * This method retrieves the session play zone units from the [PlayZoneRepository].
     *
     * @return A [Resource] object representing the result of the retrieval operation.
     *         If the retrieval is successful, a [Resource.Success] object with a list of [PlayZoneUnit] objects is returned.
     *         If an error occurs during the retrieval, a [Resource.Error] object with an error message is returned.
     * @see PlayZoneRepository
     * @see Resource
     * @see PlayZoneUnit
     */
    suspend operator fun invoke(): Resource<List<PlayZoneUnit>> {
        try {
            val units = playZoneRepository.getDistinctPlayZoneUnits()
                ?: return Resource.Error(StringResource(R.string.error_get_play_zone_units))
            return Resource.Success(units.filterNotNull().map { it.toPlayZoneUnit() })
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_play_zone_units))
        }
    }
}