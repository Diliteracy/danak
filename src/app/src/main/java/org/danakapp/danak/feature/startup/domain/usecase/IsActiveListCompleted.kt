package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class represents a function that checks if an active list is completed for a given user.
 *
 * It is used to determine if the active study list for a user is completed or not.
 *
 * @param logger The logger used for reporting errors.
 * @param unitListRepository The repository for accessing list data.
 */
class IsActiveListCompleted @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {

    /**
     * Checks if the active list is completed for the specified user.
     *
     * This function retrieves the active study list completion status from the [ListRepository] using the provided user ID.
     * If the active list is completed, it sets the active study list for the user to -1.
     *
     * @param userId The ID of the user to check the active list completion status for.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(userId: Long): State {
        return try {
            val isActiveListCompleted = unitListRepository.isActiveStudyListCompleted(userId)
            if (isActiveListCompleted) {
                unitListRepository.setActiveStudyList(userId, -1)
                State.IsComplete
            } else {
                State.IsNotComplete
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object IsComplete : State()
        object IsNotComplete : State()
        data class Failed(val throwable: Throwable) : State()
    }
}