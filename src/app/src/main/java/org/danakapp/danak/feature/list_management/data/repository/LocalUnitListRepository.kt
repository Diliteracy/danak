package org.danakapp.danak.feature.list_management.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.unit.UnitManager
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import javax.inject.Inject

class LocalUnitListRepository @Inject constructor(
    private val unitManager: UnitManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : UnitListRepository {
    override suspend fun updateListsAndUnitsInDatabase() {
        unitManager.updateListsAndUnits()
        unitExtraDataManager.setShouldUpdateUnitsInDb(false)
    }
}