package org.onebillion.onecourse.feature.asset_management.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.keepchildreninschool.core.unit.UnitManager
import org.onebillion.onecourse.feature.asset_management.domain.repository.UnitListRepository
import javax.inject.Inject

class LocalUnitListRepository @Inject constructor(
    private val unitManager: UnitManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : UnitListRepository {
    override fun updateUnitsAndListsInDatabase() {
        unitManager.updateListsAndUnits()
        unitExtraDataManager.setShouldUpdateUnitsInDb(false)
    }
}