package org.danakapp.danak.feature.explore.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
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
    private val exploreRepository: ExploreRepository
) {

    /**
     * Retrieves the count of pages based on the provided parameters.
     *
     * @param listId The ID of the list to calculate pages count for.
     * @param unitCountPerSession The number of units per session.
     * @return A Resource object containing the count of pages as an integer.
     */
    suspend operator fun invoke(listId: Long, unitCountPerSession: Int): Resource<Int> {
        return try {
            val unitsCount = exploreRepository.getUnitsCount(listId)
            val pagesCount = ceil((unitsCount / unitCountPerSession).toDouble()).toInt()
            Resource.Success(pagesCount)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_get_pages_count))
        }
    }
}