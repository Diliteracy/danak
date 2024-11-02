package org.danakapp.danak.feature.explore.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import javax.inject.Inject
import kotlin.math.ceil

/**
 * This class represents a use case for retrieving the count of pages.
 * It is responsible for calculating the number of pages based on the unit count per session.
 *
 * @see ExploreRepository
 */
class GetPagesCount @Inject constructor(
    private val logger: Logger,
    private val exploreRepository: ExploreRepository
) {

    /**
     * Retrieves the count of pages based on the provided parameters.
     *
     * @param listId The ID of the list to calculate pages count for.
     * @param unitCountPerSession The number of units per session.
     * @return State object containing the count of pages as an integer.
     */
    suspend operator fun invoke(listId: Long, unitCountPerSession: Int): State {
        return try {
            val unitsCount = exploreRepository.getUnitsCount(listId)
            val pagesCount = ceil(unitsCount * 1f / unitCountPerSession).toInt()
            State.Succeed(pagesCount)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val pageCount: Int) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}