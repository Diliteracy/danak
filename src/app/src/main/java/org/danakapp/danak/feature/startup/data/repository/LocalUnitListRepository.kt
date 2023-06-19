package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

class LocalUnitListRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : UnitListRepository {
    override fun shouldUpdateListsAndUnitsInDatabase() =
        unitExtraDataManager.shouldUpdateUnitsInDb()
}