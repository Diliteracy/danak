package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject


/**
 * The  GetSessionStarColors  class is responsible for retrieving the colors for session stars.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetSessionStarColors @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    /**
     * Retrieves the colors for session stars.
     *
     * @param sessionUnitCount The number of session units to retrieve colors for.
     * @return State object that contains a list of integers representing the colors for session stars.
     *
     */
    suspend operator fun invoke(sessionUnitCount: Int): State {
        return try {
            State.Succeed(studyRepository.getRandomStarColors(sessionUnitCount))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val starColors: List<Int>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}