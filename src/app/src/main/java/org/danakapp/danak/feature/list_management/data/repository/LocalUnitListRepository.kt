package org.danakapp.danak.feature.list_management.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.unit.UnitManager
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class represents a repository for managing unit lists and units in the database.
 *
 * It implements the [UnitListRepository] interface and provides a method for updating the lists and units in the database.
 *
 * @see UnitListRepository
 */
class LocalUnitListRepository @Inject constructor(
    private val unitManager: UnitManager,
    private val unitExtraDataManager: UnitExtraDataManager
) : UnitListRepository {

    /**
     * Updates the lists and units in the database.
     *
     * This method updates the lists and units in the database by calling the [UnitManager]'s updateListsAndUnits() method.
     * It also sets the shouldUpdateUnitsInDb flag in the [UnitExtraDataManager] to false.
     *
     * @see UnitManager
     * @see UnitExtraDataManager
     */
    override suspend fun updateListsAndUnitsInDatabase() {
        unitManager.updateListsAndUnits()
        unitExtraDataManager.setShouldUpdateUnitsInDb(false)
    }
}