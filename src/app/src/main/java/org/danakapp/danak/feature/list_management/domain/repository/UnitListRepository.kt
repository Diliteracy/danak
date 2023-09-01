package org.danakapp.danak.feature.list_management.domain.repository

interface UnitListRepository {
    /**
     * Updates lists and units in database.
     *
     */
    suspend fun updateListsAndUnitsInDatabase()
}