package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException

import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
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
     * @return A [Resource] object containing the total level count.
     *
     */
    suspend operator fun invoke(listId: Long): Resource<Int> {
        try {
            return Resource.Success(studyRepository.getTotalLevelCount(listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_session_level_count))
        }
    }
}