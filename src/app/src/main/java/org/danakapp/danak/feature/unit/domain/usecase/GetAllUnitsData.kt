package org.danakapp.danak.feature.unit.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject

/**
 * This class represents an operation to retrieving
 * all units in app.
 */
class GetAllUnitsData @Inject constructor(
    private val logger: Logger,
    private val unitRepository: UnitRepository
) {
    /**
     * This method is used to retrieving
     * all units in app.
     *
     * @return A State object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(): State {
        return try {
            val allUnits = unitRepository.getAllUnits()
            return State.Success(allUnits.map {
                mapOf(
                    "id" to it.id,
                    "target" to it.target,
                    "config" to it.config,
                    "params" to it.params
                )
            })
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        data class Success(val allUnits: List<Map<String, String>>) : State()
        data class Error(val errorMessage: String?) : State()
    }
}