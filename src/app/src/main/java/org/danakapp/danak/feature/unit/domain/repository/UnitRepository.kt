package org.danakapp.danak.feature.unit.domain.repository

import org.danakapp.danak.core.database.entity.UnitEntity

interface UnitRepository {
    /**
     * Returns details of an unit.
     *
     * @param unitId
     * @return A UnitEntity object representing the details of the unit, or null if not found.
     */
    suspend fun getUnitDetail(unitId: String): UnitEntity?
}