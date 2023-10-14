package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class represents an operation to save remedial units for given user.
 */
class SaveRemedialUnitsForUser @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    /**
     * This method is used to save remedial units for given user.
     *
     * @param userId The user id that remedial units will be saved for.
     * @param listId The list id that remedial units are from.
     * @param unitIds The ids of the remedial units.
     * @return A State object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(userId: Long, listId: Long, unitIds: List<String>): State {
        return try {
            studyRepository.saveRemedialUnits(userId, listId, unitIds)
            return State.RemedialUnitsSaved
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        object RemedialUnitsSaved : State()
        data class Error(val errorMessage: String?) : State()
    }
}