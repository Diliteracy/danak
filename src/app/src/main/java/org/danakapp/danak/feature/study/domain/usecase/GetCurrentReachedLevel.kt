package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  GetCurrentReachedLevel  class is responsible for retrieving the current reached level for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetCurrentReachedLevel @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves the current reached level for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return A  Resource  object that contains an integer representing the current reached level.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Int> {
        try {
            return Resource.Success(studyRepository.getCurrentReachedLevel(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_current_reached_level))
        }
    }
}