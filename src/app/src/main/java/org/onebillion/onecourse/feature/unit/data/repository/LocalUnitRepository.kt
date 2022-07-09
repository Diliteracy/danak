package org.onebillion.onecourse.feature.unit.data.repository

import org.keepchildreninschool.core.database.dao.UnitDAO
import org.keepchildreninschool.core.database.entity.UnitEntity
import org.onebillion.onecourse.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject

class LocalUnitRepository @Inject constructor(
    private val unitDAO: UnitDAO
) : UnitRepository {
    override suspend fun getUnitDetail(unitId: String): UnitEntity? {
        return unitDAO.getUnit(unitId)
    }
}