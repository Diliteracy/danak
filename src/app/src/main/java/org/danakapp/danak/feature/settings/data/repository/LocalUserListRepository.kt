package org.danakapp.danak.feature.settings.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.entity.UserActivityEntity
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.settings.data.data_source.remote.ReportProgressApiService
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ActivityDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.ProgressReportDto
import org.danakapp.danak.feature.settings.data.data_source.remote.dto.UserDto
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * The LocalUserListRepository class is responsible for managing local user and list data.
 * It is injected using the @Inject annotation for dependency injection.
 *
 * This class provides methods for accessing and modifying local user and list.
 *
 * @constructor Injects the dependencies required for the LocalUserListRepository.
 */
class LocalUserListRepository @Inject constructor(
    private val unitListDAO: UnitListDAO,
    private val userActivityDAO: UserActivityDAO,
    @Api private val reportProgressApiService: ReportProgressApiService,
    private val unitExtraDataManager: UnitExtraDataManager
) : UserListRepository {

    /**
     * Retrieves the count of units for a given list ID.
     *
     * @param listId The ID of the list.
     * @return The count of units for the specified list.
     */
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

    /**
     * Clears the user progress for a specific user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     */
    override suspend fun clearUserProgress(userId: Long, listId: Long) =
        userActivityDAO.clearUserActivity(userId, listId)

    /**
     * Sets the user progress for a specific user and list.
     *
     * @param userId   The ID of the user.
     * @param listId   The ID of the list.
     * @param progress The progress value to set.
     */
    override suspend fun setUserProgress(userId: Long, listId: Long, progress: Int) {
        val unitList = unitListDAO.getUnitList(listId, progress.toLong())
        userActivityDAO.setUserActivity(
            UserActivityEntity(
                userId,
                unitList!!.id,
                System.currentTimeMillis(),
                true
            )
        )
    }

    /**
     * Retrieves user progress in a list.
     *
     * @param userId   The ID of the user.
     * @param listId   The ID of the list.
     * @return The user progress in the list.
     */
    override suspend fun getUserProgress(userId: Long, listId: Long): ListProgress {
        return ListProgress(
            totalUnitsCount = unitListDAO.getUnitCountByListId(listId).toInt(),
            completedUnitsCount = userActivityDAO
                .getLastUserActivityStepInList(userId, listId)?.toInt() ?: 0
        )
    }

    /**
     * Reports users' progress by sending a progress report to the API service.
     *
     * @param deviceId The ID of the device.
     */
    override suspend fun reportUsersProgress(deviceId: String) {
        reportProgressApiService.sendProgressReport(
            ProgressReportDto(
                tabletId = deviceId,
                users = userActivityDAO.getUsersActivityInLists()
                    .groupBy {
                        it.userFirstName to it.userLastName
                    }
                    .map { entry ->
                        UserDto(
                            entry.key.first,
                            entry.key.second,
                            entry.value.map {
                                ActivityDto(
                                    it.uniqueListName,
                                    it.persianListName,
                                    it.totalUnits,
                                    it.completedUnits
                                )
                            })
                    }
            )
        )
    }

    /**
     * Sets the active study list for a specific user.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     */
    override suspend fun setActiveStudyList(userId: Long, listId: Long) {
        unitExtraDataManager.setActiveStudyList(userId, listId)
    }
}