package org.danakapp.danak.feature.unit.domain.repository

import org.danakapp.danak.feature.unit.domain.model.Unit

interface UnitRepository {
    /**
     * Returns details of an unit.
     *
     * @param unitId
     * @return A UnitEntity object representing the details of the unit, or null if not found.
     */
    suspend fun getUnitDetail(unitId: String): Unit?

    /**
     * Returns list of units that the given user has passed in the given list.
     *
     * @param userId The id of the user.
     * @param listId The id of the list.
     * @param threshold The threshold that defines how many units will be returned at most
     * starting from the last passed unit.
     * @param lastPassedStepOverride If it's not null then this will be recognized as
     * the last step that the user passed in list.
     * @return List of passed units.
     */
    suspend fun getUserPassedUnitsInList(
        userId: Long,
        listId: Long,
        threshold: Int? = null,
        lastPassedStepOverride: Int? = null
    ): List<Unit>

    /**
     * Returns all units available in app.
     *
     * @return list of all units.
     */
    suspend fun getAllUnits(): List<Unit>
}