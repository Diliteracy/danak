package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.model.DiagnosticsQuestion
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

/**
 * This class represents an operation to save user's diagnostics activity.
 */
class SaveUserDiagnosticsActivity @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    /**
     * This method is used to save user's diagnostics activity.
     *
     * @param userId The ID of the user that did the activity.
     * @param listId The ID of the list in which the activity occurred.
     * @param timeSpent The time that user spent to complete the diagnostics unit.
     * @return A State object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(
        userId: Long,
        listId: Long,
        timeSpent: Long,
        totalQuestionsCount: Int,
        wrongAnswersCount: Int,
        askedQuestions: List<DiagnosticsQuestion>,
        remedialUnitIds: List<String>? = null
    ): State {
        try {
            withContext(NonCancellable) {
                // advance the user progress in list
                val lastCompletedStep =
                    max(studyRepository.getLastCompletedUnitStep(userId, listId), 0)
                val unitListId = studyRepository.getUnitListId(listId, lastCompletedStep + 1)!!
                studyRepository.setUserProgressInStudyUnits(userId, unitListId, timeSpent)

                // save diagnostics activity data
                studyRepository.saveDiagnosticsActivity(
                    userId = userId,
                    unitListId = unitListId,
                    totalQuestionsCount = totalQuestionsCount,
                    wrongAnswersCount = wrongAnswersCount,
                    questions = askedQuestions
                )

                // save remedial units if there is any
                remedialUnitIds?.let {
                    studyRepository.saveRemedialUnits(userId, listId, it)
                }
            }
            return State.Succeed
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}