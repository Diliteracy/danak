package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class is a repository for managing local unit lists.
 * It implements the [UnitListRepository] interface.
 *
 * @param unitExtraDataManager The data manager for unit extras.
 */
class LocalUnitListRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : UnitListRepository {
    override fun shouldUpdateListsAndUnitsInDatabase() =
        unitExtraDataManager.shouldUpdateUnitsInDb()
}