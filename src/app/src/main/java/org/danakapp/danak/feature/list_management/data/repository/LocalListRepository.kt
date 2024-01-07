package org.danakapp.danak.feature.list_management.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.ListEntity
import org.danakapp.danak.core.database.entity.ListWithProgressEntity
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

/**
 * This class represents a repository for local list data.
 *
 * It implements the [ListRepository] interface and provides methods for accessing and manipulating list data in the local database.
 *
 * @see ListRepository
 */
class LocalListRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val userActivityDAO: UserActivityDAO,
    private val unitListDAO: UnitListDAO,
    private val unitExtraDataManager: UnitExtraDataManager
) : ListRepository {

    /**
     * Retrieves the active study list for a specific user.
     *
     * This method retrieves the active study list for a specific user from the local database using the [ListDAO] and [UnitExtraDataManager] classes.
     * The userId parameter specifies the ID of the user.
     *
     * @param userId The ID of the user.
     * @return The [ListEntity] representing the active study list for the user.
     *         Returns null if no active study list is found.
     * @see ListDAO
     * @see UnitExtraDataManager
     * @see ListEntity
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
     * @see UnitExtraDataManager
     */

    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
    }

    /**
     * Retrieves the study lists with user progress status for a specific user.
     *
     * This method retrieves the study lists with user progress status for a specific user from the local database using the [UserActivityDAO] class.
     * The userId parameter specifies the ID of the user.
     *
     * @param userId The ID of the user.
     * @return A list of [ListWithProgressEntity] objects representing the study lists with user progress status.
     * @see UserActivityDAO
     * @see ListWithProgressEntity
     */
    override suspend fun getStudyListsWithUserProgressStatus(userId: Long): List<ListWithProgressEntity> {
        return userActivityDAO.getStudyListsWithUserProgress(userId)
    }


    /**
     * Removes user progress for a specific user and study list.
     *
     * This method removes user progress for a specific user and study list from the local database using the [UserActivityDAO] class.
     * The userId parameter specifies the ID of the user, and the listId parameter specifies the ID of the study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @see UserActivityDAO
     */
    override suspend fun removeUserProgress(userId: Long, listId: Long) {
        userActivityDAO.clearUserActivity(userId, listId)
    }

    /**
     * Resets the work day completion status for a specific user and study list.
     *
     * This method resets the work day completion status for a specific user and study list using the [UnitExtraDataManager] class.
     * The userId parameter specifies the ID of the user, and the listId parameter specifies the ID of the study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @see UnitExtraDataManager
     */
    override suspend fun resetWorkDayCompletionStatus(
        userId: Long,
        listId: Long
    ) {
        unitExtraDataManager.setWorkDayCompleted(userId, listId, false)
    }

    /**
     * Resets the study unit index for a specific user and study list.
     *
     * This method resets the study unit index for a specific user and study list using the [UnitExtraDataManager] class.
     * The userId parameter specifies the ID of the user, and the listId parameter specifies the ID of the study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @see UnitExtraDataManager
     */
    override suspend fun resetStudyUnitIndex(userId: Long, listId: Long) =
        unitExtraDataManager.setCurrentStudyUnitIndex(userId, listId, 1)

    /**
     * Resets the level for a specific user and study list.
     *
     * This method resets the level for a specific user and study list using the [UnitExtraDataManager] class.
     * The userId parameter specifies the ID of the user, and the listId parameter specifies the ID of the study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @see UnitExtraDataManager
     */
    override suspend fun resetLevel(userId: Long, listId: Long) =
        unitExtraDataManager.setLastReachedLevel(userId, listId, 0)
}