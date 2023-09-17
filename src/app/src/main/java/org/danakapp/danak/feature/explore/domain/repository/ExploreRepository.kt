package org.danakapp.danak.feature.explore.domain.repository

import org.danakapp.danak.core.database.entity.UnitEntity

interface ExploreRepository {
    /**
     * Returns units count of given list.
     *
     * @param listId
     * @return number of units in specific list
     */
    suspend fun getUnitsCount(listId: Long): Int

    /**
     * Returns units of a page
     *
     * @param listId id of the list which units will be retrieved from
     * @param pageNumber the number of the page
     * @param unitCount number of units which will be in the result list
     * @return a list of units
     */
    suspend fun getUnits(listId: Long, pageNumber: Int, unitCount: Int): List<UnitEntity>
}