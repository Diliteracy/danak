package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.model.Unit
import org.danakapp.danak.feature.study.domain.model.toUnit
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max


/**
 * The  GetSessionStudyUnits  class is responsible for retrieving study units for a session.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetSessionStudyUnits @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves study units for a session.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param sessionUnitCount The number of study units to retrieve for the session.
     * @return State object that contains a list of  Unit  objects representing the study units for the session.
     */
    suspend operator fun invoke(
        userId: Long,
        listId: Long,
        sessionUnitCount: Int
    ): State {
        return try {
            val lastCompletedUnitStep = studyRepository.getLastCompletedUnitStep(userId, listId)
            if (studyRepository.isStudyWorkDayChanged(userId, listId)) {
                State.Succeed(
                    studyRepository.getStudyUnits(
                        listId,
                        lastCompletedUnitStep + 1,
                        sessionUnitCount
                    ).map { it.toUnit() })
            } else {
                val currentStudyUnitIndex = studyRepository.getStudyUnitIndex(userId, listId)
                val startStep = max(lastCompletedUnitStep - (currentStudyUnitIndex - 2), 1)
                State.Succeed(
                    studyRepository.getStudyUnits(
                        listId,
                        startStep,
                        sessionUnitCount
                    ).map { it.toUnit() })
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
        data class Succeed(val units: List<Unit>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}