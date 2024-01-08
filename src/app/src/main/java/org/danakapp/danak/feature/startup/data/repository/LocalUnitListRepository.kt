package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.ListEntity
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class is a repository for managing local unit lists.
 * It implements the [UnitListRepository] interface.
 *
 * @param unitExtraDataManager The data manager for unit extras.
 */
class LocalUnitListRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager,
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO
) : UnitListRepository {
    /**
     * Checks if database should be updated with units and lists in assets.
     *
     * @return true if database should be updated false otherwise.
     */
    override fun shouldUpdateListsAndUnitsInDatabase() =
        unitExtraDataManager.shouldUpdateUnitsInDb()

    /**
     * Retrieves the active study list for a specific user.
     *
     * This method retrieves the active study list for a specific user from the local database using the [ListDAO] and [UnitExtraDataManager] classes.
     * The userId parameter specifies the ID of the user.
     *
     * @param userId The ID of the user.
     * @return The [ListEntity] representing the active study list for the user.
     *         Returns null if no active study list is found.
     */
    override suspend fun getActiveStudyList(userId: Long): ListEntity? {
        return listDAO.getListById(unitExtraDataManager.getActiveStudyList(userId))
    }

    /**
     * Sets the active study list for a specific user.
     *
     * This method sets the active study list for a specific user in the local database using the [UnitExtraDataManager] class.
     * The userId parameter specifies the ID of the user, and the listId parameter specifies the ID of the list to set as active.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list to set as active.
     */

    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
    }

    /**
     * Checks if the active study list for a specific user is completed.
     *
     * @param userId The ID of the user.
     * @return True if the active study list is completed, false otherwise.
     */
    override suspend fun isActiveStudyListCompleted(userId: Long): Boolean {
        val activeList = listDAO.getListById(unitExtraDataManager.getActiveStudyList(userId))
            ?: return true
        val totalUnits = unitListDAO.getUnitCountByListId(activeList.id)
        val completedUnits = userActivityDAO
            .getLastUserActivityStepInList(userId, activeList.id)?.toInt() ?: 0
        return completedUnits >= totalUnits
    }
}