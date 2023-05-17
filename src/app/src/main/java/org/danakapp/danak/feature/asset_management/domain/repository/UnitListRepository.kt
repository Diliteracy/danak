package org.danakapp.danak.feature.asset_management.domain.repository

interface UnitListRepository {
    /**
     * Updates units and lists in database.
     *
     */
    suspend fun updateUnitsAndListsInDatabase()

    /**
     * Checks if database should be updated for dev variant.
     *
     * @return true if database should be updated, false otherwise.
     */
    fun shouldUpdateDatabaseInDevFlavor(): Boolean
}