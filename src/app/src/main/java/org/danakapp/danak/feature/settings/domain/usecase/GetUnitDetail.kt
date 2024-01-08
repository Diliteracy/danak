package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.model.Unit
import org.danakapp.danak.feature.settings.domain.model.toUnit
import org.danakapp.danak.feature.settings.domain.repository.UnitRepository
import javax.inject.Inject

/**
 * The  GetUnitDetail  class is responsible for retrieving the details of a unit based on the provided unit ID.
 *
 */
class GetUnitDetail @Inject constructor(
    private val logger: Logger,
    private val unitRepository: UnitRepository
) {
    /**
     * Retrieves the details of a unit based on the provided unit ID.
     *
     * @param unitId The ID of the unit.
     * @return State object containing the unit details if successful, or an error message if unsuccessful.
     *
     */
    suspend operator fun invoke(unitId: String): State {
        return try {
            val unitEntity = unitRepository.getUnitDetail(unitId)!!
            val unit = unitEntity.toUnit()
            State.Succeed(unit)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val unit: Unit) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}