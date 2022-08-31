package org.keepchildreninschool.danak.feature.asset_management.data.repository

import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
import org.keepchildreninschool.danak.core.unit.UnitManager
import org.keepchildreninschool.danak.feature.asset_management.domain.repository.UnitListRepository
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