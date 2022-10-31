package org.danakapp.danak.feature.explore.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.explore.domain.model.toUnit
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import org.danakapp.danak.feature.explore.domain.model.Unit
import javax.inject.Inject

class GetExploreUnits @Inject constructor(
    private val exploreRepository: ExploreRepository
) {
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_explore_units))
        }
    }
}