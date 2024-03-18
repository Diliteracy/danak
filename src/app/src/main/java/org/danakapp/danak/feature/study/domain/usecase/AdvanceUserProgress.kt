package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

/**
 * The  AdvanceUserProgress  class is responsible for advancing the user's progress in a study unit.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class AdvanceUserProgress @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Advances the user's progress in a study unit.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @param timeSpent The time that user spent to complete the last unit.
     * @return State object that contains the result of the operation.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long, timeSpent: Long): State {
        return try {
            val lastCompletedStep = max(studyRepository.getLastCompletedUnitStep(userId, listId), 0)
            val unitListId = studyRepository.getUnitListId(listId, lastCompletedStep + 1)!!
            studyRepository.setUserProgressInStudyUnits(userId, unitListId, timeSpent)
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