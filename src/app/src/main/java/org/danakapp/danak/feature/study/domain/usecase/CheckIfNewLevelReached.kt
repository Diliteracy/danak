package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  CheckIfNewLevelReached  class is responsible for checking if a new level has been reached by a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class CheckIfNewLevelReached @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Checks if a new level has been reached by a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return A  Resource  object that contains a boolean indicating if a new level has been reached.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Boolean> {
        try {
            val currentReachedLevel = studyRepository.getCurrentReachedLevel(userId, listId)
            val isNewLevelReached = studyRepository.isNewLevelReached(userId, listId)
            if (isNewLevelReached) {
                studyRepository.setLastReachedLevel(userId, listId, currentReachedLevel)
            }
            return Resource.Success(isNewLevelReached)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_if_new_level_reached))
        }
    }
}