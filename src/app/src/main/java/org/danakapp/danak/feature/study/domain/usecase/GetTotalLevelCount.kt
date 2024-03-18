package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class is responsible for retrieving the total level count for a given list ID.
 * It uses the [StudyRepository] to fetch the total level count.
 *
 * @param logger The logger used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class GetTotalLevelCount @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    /**
     * Retrieves the total level count for a given list ID.
     *
     * @param listId The ID of the list.
     * @return State object containing the total level count.
     *
     */
    suspend operator fun invoke(listId: Long): State {
        return try {
            State.Succeed(studyRepository.getTotalLevelCount(listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val totalLevelCount: Int) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}