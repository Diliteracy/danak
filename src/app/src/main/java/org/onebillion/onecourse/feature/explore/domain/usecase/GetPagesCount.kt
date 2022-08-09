package org.onebillion.onecourse.feature.explore.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.explore.domain.repository.ExploreRepository
import javax.inject.Inject
import kotlin.math.ceil

class GetPagesCount @Inject constructor(
    private val exploreRepository: ExploreRepository
) {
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