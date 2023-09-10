package org.danakapp.danak.feature.unit.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.unit.domain.model.toUnit
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import org.danakapp.danak.feature.unit.domain.model.Unit
import javax.inject.Inject

/**
 * The  GetUnitDetail  class is responsible for retrieving the details of a unit based on the provided unit ID.
 *
 */
class GetUnitDetail @Inject constructor(
    private val logger: Logger,
    private val unitRepository: UnitRepository
) {
    /**
     * Retrieves the details of a unit based on the provided unit ID.
     *
     * @param unitId The ID of the unit.
     * @return A Resource object containing the unit details if successful, or an error message if unsuccessful.
     *
     */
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