package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

/**
 * The  CheckIfStudyWorkDayIsComplete  class is responsible for checking if the study work day is complete for a user in a study list.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class CheckIfStudyWorkDayIsComplete @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Checks if the study work day is complete for a user in a study list.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the list.
     * @return A  Resource  object that contains a boolean indicating if the study work day is complete.
     *
     */
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Boolean> {
        try {
            if (studyRepository.isStudyWorkDayChanged(userId, listId)) {
                studyRepository.resetStudyWorkDay(userId, listId)
                return Resource.Success(false)
            }
            return Resource.Success(studyRepository.isStudyWorkDayComplete(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_if_study_work_day_is_complete))
        }
    }
}