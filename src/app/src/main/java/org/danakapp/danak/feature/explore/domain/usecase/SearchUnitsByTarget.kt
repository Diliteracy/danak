package org.danakapp.danak.feature.explore.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import javax.inject.Inject

/**
 * This class represents a use case for searching for units by their targets in a list.
 */
class SearchUnitsByTarget @Inject constructor(
    private val logger: Logger,
    private val exploreRepository: ExploreRepository
) {

    /**
     * Searches for units by their targets in a list.
     *
     * @param listId The ID of the list to search the unit in it.
     * @param unitTarget The target of the unit to be searched.
     * @return State object containing the result of the operation.
     */
    suspend operator fun invoke(listId: Long, unitTarget: String): State {
        return try {
            val unitSteps = exploreRepository.findUnitStepsInListByTarget(listId, unitTarget)
            if (unitSteps.isEmpty()) {
                State.UnitNotFound
            } else {
                State.UnitFound(unitSteps)
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class UnitFound(val foundUnitsSteps: List<Int>) : State()
        object UnitNotFound : State()
        data class Failed(val throwable: Throwable) : State()
    }
}