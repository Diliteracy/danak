package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * This class represents a use case for updating user progress.
 *
 * It is responsible for updating the progress of a user by invoking methods from the [UserListRepository].
 * The class is designed to be used as a function call, taking the progress, user ID, and active list ID as parameters.
 *
 * @param logger The logger instance used for error reporting.
 * @param userListRepository The repository for accessing user List data.
 */
class UpdateUserProgress @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Updates the progress of a user.
     *
     * @param progress The progress value to update for the user.
     * @param userId The ID of the user to update the progress for.
     * @param activeListId The ID of the active list for the user.
     * @return State object indicating the result of the update process.
     */
    suspend operator fun invoke(progress: Int, userId: Long, activeListId: Long): State {
        return try {
            userListRepository.clearUserProgress(userId, activeListId)
            if (progress != 0) {
                userListRepository.setUserProgress(userId, activeListId, progress)
            }

            // set user's active list id to -1 so list management opens in next startup
            if (userListRepository.getUnitsCount(activeListId) <= progress) {
                userListRepository.setActiveStudyList(userId, -1)
            }

            State.Succeed
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}