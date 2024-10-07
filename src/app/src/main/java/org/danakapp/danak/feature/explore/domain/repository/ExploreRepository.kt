package org.danakapp.danak.feature.explore.domain.repository

import org.danakapp.danak.feature.explore.domain.model.Unit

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
    suspend fun getUnits(listId: Long, pageNumber: Int, unitCount: Int): List<Unit>

    /**
     * Returns the given unit's steps in the given list.
     *
     * @param listId id of the list to find the unit in.
     * @param unitId id of the unit to search for.
     */
    suspend fun findUnitStepsInListById(listId: Long, unitId: String): List<Int>

    /**
     * Returns the given unit's steps in the given list.
     *
     * @param listId id of the list to find the unit in.
     * @param target target of the unit to search for.
     */
    suspend fun findUnitStepsInListByTarget(listId: Long, target: String): List<Int>
}