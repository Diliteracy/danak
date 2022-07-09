package org.onebillion.onecourse.feature.unit.domain.repository

import org.keepchildreninschool.core.database.entity.UnitEntity

interface UnitRepository {
    /**
     * Returns details of an unit.
     *
     * @param unitId
     * @return
     */
    suspend fun getUnitDetail(unitId: String): UnitEntity?
}