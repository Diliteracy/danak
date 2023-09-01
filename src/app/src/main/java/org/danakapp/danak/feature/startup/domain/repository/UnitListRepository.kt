package org.danakapp.danak.feature.startup.domain.repository

interface UnitListRepository {
    /**
     * Checks if database should be updated with units and lists in assets.
     *
     * @return true if database should be updated false otherwise.
     */
    fun shouldUpdateListsAndUnitsInDatabase(): Boolean
}