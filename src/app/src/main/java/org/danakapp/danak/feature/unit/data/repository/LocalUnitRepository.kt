package org.danakapp.danak.feature.unit.data.repository

import org.danakapp.danak.core.database.dao.UnitDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject

class LocalUnitRepository @Inject constructor(
    private val unitDAO: UnitDAO
) : UnitRepository {
    override suspend fun getUnitDetail(unitId: String): UnitEntity? {
        return unitDAO.getUnit(unitId)
    }
}