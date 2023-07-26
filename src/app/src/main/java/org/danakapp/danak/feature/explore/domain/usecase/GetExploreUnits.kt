package org.danakapp.danak.feature.explore.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.explore.domain.model.toUnit
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import org.danakapp.danak.feature.explore.domain.model.Unit
import javax.inject.Inject

/**
 * This class represents a use case for retrieving explore units.
 * It is responsible for fetching units from the ExploreRepository.
 *
 * @see ExploreRepository
 */
class GetExploreUnits @Inject constructor(
    private val logger: Logger,
    private val exploreRepository: ExploreRepository
) {
    /**
     * Retrieves a list of explore units based on the provided parameters.
     *
     * @param listId The ID of the list to retrieve units from.
     * @param pageNumber The page number of the units to retrieve.
     * @param sessionUnitCount The number of units to retrieve per session.
     * @return A Resource object containing a list of Unit objects.
     */
    suspend operator fun invoke(
        listId: Long,
        pageNumber: Int,
        sessionUnitCount: Int
    ): Resource<List<Unit>> {
        try {
            return Resource.Success(exploreRepository.getUnits(
                listId, pageNumber, sessionUnitCount
            ).map { it.toUnit() })
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_explore_units))
        }
    }
}