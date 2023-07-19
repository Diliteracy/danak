package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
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
     * @return A  Resource  object that contains a list of integers representing the colors for session levels.
     */
    suspend operator fun invoke(levelCount: Int): Resource<List<Int>> {
        try {
            return Resource.Success(studyRepository.getRandomLevelColors(levelCount))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_session_rect_colors))
        }
    }
}