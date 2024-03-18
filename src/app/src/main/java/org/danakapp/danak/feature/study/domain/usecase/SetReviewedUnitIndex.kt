package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class is responsible for setting the reviewed unit index for a given user and list.
 * It uses the [StudyRepository] to update the reviewed unit index.
 *
 * @param logger The logger used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class SetReviewedUnitIndex @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Sets the reviewed unit index for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @param unitIndex The index of the unit to set as reviewed.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long, unitIndex: Int): State {
        return try {
            studyRepository.setReviewedUnitIndex(userId, listId, unitIndex)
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