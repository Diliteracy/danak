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
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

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

    override suspend fun findUnitStepsInListById(listId: Long, unitId: String) =
        unitListDAO.findUnitStepsInListById(listId, unitId).map { it.toInt() }

    override suspend fun findUnitStepsInListByTarget(listId: Long, target: String) =
        unitListDAO.findUnitStepsInListByTarget(listId, target).map { it.toInt() }
}