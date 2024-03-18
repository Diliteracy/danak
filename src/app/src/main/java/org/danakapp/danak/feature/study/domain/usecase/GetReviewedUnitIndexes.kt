package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  GetReviewedUnitIndexes  class is responsible for retrieving the indexes of the reviewed units for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class GetReviewedUnitIndexes @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves the indexes of the reviewed units for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return State object that contains a list of integers representing the indexes of the reviewed units.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            State.Succeed(studyRepository.getReviewedUnitIndexes(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val unitIndexes: List<Int>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}