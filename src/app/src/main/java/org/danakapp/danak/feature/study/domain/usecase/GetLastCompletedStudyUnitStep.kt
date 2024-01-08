package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  GetLastCompletedStudyUnitStep  class is responsible for retrieving the last completed study unit step for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class GetLastCompletedStudyUnitStep @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves the last completed study unit step for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return State object that contains an integer representing the last completed study unit step.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            State.Succeed(studyRepository.getLastCompletedUnitStep(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val lastCompletedUnitStep: Int) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}