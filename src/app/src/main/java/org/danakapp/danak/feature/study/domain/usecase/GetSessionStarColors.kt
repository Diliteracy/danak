package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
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
     * @return A  Resource  object that contains a list of integers representing the colors for session stars.
     *
     */
    suspend operator fun invoke(sessionUnitCount: Int): Resource<List<Int>> {
        try {
            return Resource.Success(studyRepository.getRandomStarColors(sessionUnitCount))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_session_star_colors))
        }
    }
}