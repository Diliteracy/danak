package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * This class is responsible for retrieving the index of a study unit for a given user and list.
 * It uses the [StudyRepository] to fetch the study unit index.
 *
 * @param logger The logger used for error reporting.
 * @param studyRepository The repository used to access study data.
 */
class GetStudyUnitIndex @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    /**
     * Retrieves the index of a study unit for a given user and list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return A [Resource] object containing the study unit index.
     */
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Int> {
        try {
            return Resource.Success(studyRepository.getStudyUnitIndex(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_study_unit_index))
        }
    }
}