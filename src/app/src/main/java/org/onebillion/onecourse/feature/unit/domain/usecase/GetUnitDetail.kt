package org.onebillion.onecourse.feature.unit.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.list_management.domain.model.toList
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import org.onebillion.onecourse.feature.unit.domain.model.Unit
import org.onebillion.onecourse.feature.unit.domain.model.toUnit
import org.onebillion.onecourse.feature.unit.domain.repository.UnitRepository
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