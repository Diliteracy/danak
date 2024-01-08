package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

/**
 * This class represents a function that removes a user's progress in a list.
 *
 * It is used to reset the user's progress in a specific list, including their work day completion status, study unit index, and level.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for accessing list data.
 */
class RemoveUserProgressInList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Removes a user's progress in a list.
     *
     * This function calls the necessary methods in the [ListRepository] to remove the user's progress in the specified list.
     *
     * @param userId The ID of the user whose progress needs to be removed.
     * @param listId The ID of the list from which to remove the user's progress.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            listRepository.removeUserProgress(userId, listId)
            listRepository.resetWorkDayCompletionStatus(userId, listId)
            listRepository.resetStudyUnitIndex(userId, listId)
            listRepository.resetLevel(userId, listId)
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