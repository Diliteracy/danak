package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  GetCurrentReachedLevel  class is responsible for retrieving the current reached level for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetCurrentReachedLevel @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves the current reached level for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return State object that contains an integer representing the current reached level.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            State.Succeed(studyRepository.getCurrentReachedLevel(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val reachedLevel: Int) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}