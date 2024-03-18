package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  CheckIfStudyWorkDayIsComplete  class is responsible for checking if the study work day is complete for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class CheckIfStudyWorkDayIsComplete @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Checks if the study work day is complete for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return State object that contains a boolean indicating if the study work day is complete.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        try {
            if (studyRepository.isStudyWorkDayChanged(userId, listId)) {
                studyRepository.resetStudyWorkDay(userId, listId)
                return State.IsNotComplete
            }
            return if (studyRepository.isStudyWorkDayComplete(userId, listId)) {
                State.IsComplete
            } else {
                State.IsNotComplete
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Failed(e)
        }
    }

    sealed class State {
        object IsComplete : State()
        object IsNotComplete : State()
        data class Failed(val throwable: Throwable) : State()
    }
}