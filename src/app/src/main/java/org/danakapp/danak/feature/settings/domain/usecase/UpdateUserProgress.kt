package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * This class represents a use case for updating user progress.
 *
 * It is responsible for updating the progress of a user by invoking methods from the [SettingsRepository].
 * The class is designed to be used as a function call, taking the progress, user ID, and active list ID as parameters.
 *
 * @param logger The logger instance used for error reporting.
 * @param settingsRepository The repository for accessing settings data.
 * @see Logger
 * @see SettingsRepository
 */
class UpdateUserProgress @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Updates the progress of a user.
     *
     * This method updates the progress of a user by calling methods from the [SettingsRepository].
     * It first clears the user's progress for the specified active list using the [clearUserProgress] method.
     * If the progress is not zero, it sets the user's progress for the active list using the [setUserProgress] method.
     *
     * If the user has completed the active list, it sets the user's active list ID to -1 so that list management opens in the next startup.
     * This is done by calling the [setActiveStudyList] method with the user ID and -1 as parameters.
     *
     * The method returns a [Resource] object indicating the result of the update process.
     * It returns [Resource.Success] with a null value if the update is successful.
     * If an exception occurs during the update process, it logs the error using the [logger] and returns [Resource.Error] with an error message.
     *
     * @param progress The progress value to update for the user.
     * @param userId The ID of the user to update the progress for.
     * @param activeListId The ID of the active list for the user.
     * @return A [Resource] object indicating the result of the update process.
     * @see Resource
     */
    suspend operator fun invoke(progress: Int, userId: Long, activeListId: Long): Resource<Unit?> {
        return try {
            userListRepository.clearUserProgress(userId, activeListId)
            if (progress != 0) {
                userListRepository.setUserProgress(userId, activeListId, progress)
            }

            // set user's active list id to -1 so list management opens in next startup
            if (userListRepository.getUnitsCount(activeListId) <= progress) {
                userListRepository.setActiveStudyList(userId, -1)
            }

            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_update_user_progress))
        }
    }
}