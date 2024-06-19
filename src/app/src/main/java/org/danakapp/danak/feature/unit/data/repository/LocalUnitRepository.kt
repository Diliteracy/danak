package org.danakapp.danak.feature.unit.data.repository

import org.danakapp.danak.core.database.dao.UnitDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.unit.domain.model.Unit
import org.danakapp.danak.feature.unit.domain.model.toUnit
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject


/**
 * The  LocalUnitRepository  class is responsible for retrieving unit details from a local data source.
 */
class LocalUnitRepository @Inject constructor(
    private val unitDAO: UnitDAO,
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO
) : UnitRepository {

    /**
     * Retrieves the details of a unit based on the provided unit ID.
     *
     * @param unitId The ID of the unit.
     * @return The UnitEntity object representing the unit details, or null if the unit is not found.
     *
     */
    override suspend fun getUnitDetail(unitId: String): UnitEntity? {
        return unitDAO.getUnit(unitId)
    }

    /**
     * Returns list of units that the given user has passed in the given list.
     *
     * @param userId The id of the user.
     * @param listId The id of the list.
     * @return List of passed units.
     */
    override suspend fun getUserPassedUnitsInList(
        userId: Long,
        listId: Long
    ): List<Unit> {
        val endStep = userActivityDAO.getLastUserActivityStepInList(
            userId = userId,
            listId = listId
        ) ?: 0
        return unitListDAO.getStudyUnits(listId = listId, endStepExclusive = endStep.toInt())
            .map {
                it.toUnit()
            }
    }

    /**
     * Returns all units available in app.
     *
     * @return list of all units.
     */
    override suspend fun getAllUnits(): List<Unit> {
        return unitDAO.getAllUnits()
            ?.map {
                it.toUnit()
            } ?: emptyList()
    }
}