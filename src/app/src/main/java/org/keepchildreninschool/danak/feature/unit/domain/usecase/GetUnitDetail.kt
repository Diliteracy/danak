package org.keepchildreninschool.danak.feature.unit.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.unit.domain.model.Unit
import org.keepchildreninschool.danak.feature.unit.domain.model.toUnit
import org.keepchildreninschool.danak.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject

class GetUnitDetail @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_unit_detail))
        }
    }
}