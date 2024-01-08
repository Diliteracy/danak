package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class is responsible for increasing the study unit index for a given user and list.
 * It uses the [StudyRepository] to fetch and update the study unit index.
 *
 * @param logger The logger used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class IncreaseStudyUnitIndex @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Increases the study unit index for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): State {
        return try {
            val resultUnitIndex = studyRepository.getStudyUnitIndex(userId, listId) + 1
            studyRepository.setStudyUnitIndex(userId, listId, resultUnitIndex)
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