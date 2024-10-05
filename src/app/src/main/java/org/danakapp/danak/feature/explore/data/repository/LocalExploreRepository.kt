package org.danakapp.danak.feature.explore.data.repository

import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.feature.explore.domain.model.Unit
import org.danakapp.danak.feature.explore.domain.repository.ExploreRepository
import javax.inject.Inject

/**
 * This class represents a repository for exploring local units.
 * It implements the ExploreRepository interface.
 *
 * @see ExploreRepository
 */
class LocalExploreRepository @Inject constructor(
    private val unitListDAO: UnitListDAO
) : ExploreRepository {

    /**
     * Retrieves the count of units for a given list ID.
     *
     * @param listId The ID of the list to retrieve unit count for.
     * @return The count of units as an integer.
     */
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

    /**
     * Retrieves a list of study units based on the provided parameters.
     *
     * @param listId The ID of the list to retrieve units from.
     * @param pageNumber The page number of the units to retrieve.
     * @param unitCount The number of units to retrieve per page.
     * @return A list of study units.
     */
    override suspend fun getUnits(
        listId: Long,
        pageNumber: Int,
        unitCount: Int
    ): List<Unit> {
        val unitEntities = unitListDAO.getUnitsWithUnitList(
            listId = listId,
            startStep = (pageNumber - 1) * unitCount + 1,
            unitCount = unitCount
        )
        return unitEntities.map {
            Unit(
                id = it.unit.id,
                icon = it.unit.icon,
                stepInList = it.unitList.step.toInt()
            )
        }
    }
}