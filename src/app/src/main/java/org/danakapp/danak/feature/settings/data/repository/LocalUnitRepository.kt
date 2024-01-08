package org.danakapp.danak.feature.settings.data.repository

import org.danakapp.danak.core.database.dao.UnitDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.settings.domain.repository.UnitRepository
import javax.inject.Inject


/**
 * The  LocalUnitRepository  class is responsible for retrieving unit details from a local data source.
 */
class LocalUnitRepository @Inject constructor(
    private val unitDAO: UnitDAO
) : UnitRepository {

    /**
     * Retrieves the details of a unit based on the provided unit ID.
     *
     * @param unitId The ID of the unit.
     * @return The UnitEntity object representing the unit details, or null if the unit is not found.
     *
     */
    override suspend fun getUnitDetail(unitId: String): UnitEntity? {
        return unitDAO.getUnit(unitId)
    }
}