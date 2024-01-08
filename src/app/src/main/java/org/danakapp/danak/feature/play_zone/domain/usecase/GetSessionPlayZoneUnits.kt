package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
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
     * @return State object representing the result of the retrieval operation.
     */
    suspend operator fun invoke(): State {
        return try {
            val units = playZoneRepository.getDistinctPlayZoneUnits()
            State.Succeed(units!!.filterNotNull().map { it.toPlayZoneUnit() })
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val units: List<PlayZoneUnit>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}