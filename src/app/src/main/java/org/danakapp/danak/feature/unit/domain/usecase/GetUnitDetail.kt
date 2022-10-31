package org.danakapp.danak.feature.unit.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.unit.domain.model.toUnit
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import org.danakapp.danak.feature.unit.domain.model.Unit
import javax.inject.Inject

class GetUnitDetail @Inject constructor(
    private val unitRepository: UnitRepository
) {
    suspend operator fun invoke(unitId: String): Resource<Unit> {
        try {
            val unitEntity = unitRepository.getUnitDetail(unitId)
                ?: return Resource.Error(StringResource(R.string.error_get_unit_detail))
            val unit = unitEntity.toUnit()
            return Resource.Success(unit)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_unit_detail))
        }
    }
}