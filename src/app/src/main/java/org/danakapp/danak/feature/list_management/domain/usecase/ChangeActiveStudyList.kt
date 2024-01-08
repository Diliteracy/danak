package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

/**
 * This class represents an operation to change the active study list for a user.
 *
 * It is responsible for setting the active study list in the [ListRepository] and handling any exceptions that occur during the process.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for managing study lists.
 */
class ChangeActiveStudyList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Changes the active study list for a user.
     *
     * This method sets the active study list for the specified user by calling the [ListRepository]'s setActiveStudyList() method.
     * It returns a State object indicating the result of the operation.
     *
     * @param userId The ID of the user for whom to change the active study list.
     * @param listId The ID of the study list to set as the active study list.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            listRepository.setActiveStudyList(userId, listId)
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