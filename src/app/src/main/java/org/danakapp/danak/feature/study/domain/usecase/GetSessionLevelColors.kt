package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  GetSessionLevelColors  class is responsible for retrieving the colors for session levels.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetSessionLevelColors @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves the colors for session levels.
     *
     * @param levelCount The number of levels to retrieve colors for.
     * @return State object that contains a list of integers representing the colors for session levels.
     */
    suspend operator fun invoke(levelCount: Int): State {
        return try {
            State.Succeed(studyRepository.getRandomLevelColors(levelCount))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val levelColors: List<Int>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}