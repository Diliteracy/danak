package org.keepchildreninschool.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

class AdvanceUserProgress @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Unit?> {
        try {
            val lastCompletedStep = max(studyRepository.getLastCompletedUnitStep(userId, listId), 0)
            val unitListId = studyRepository.getUnitListId(listId, lastCompletedStep + 1)
                ?: return Resource.Error(StringResource(R.string.error_advance_user_progress))
            studyRepository.setUserProgressInStudyUnits(userId, unitListId)
            return Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_advance_user_progress))
        }
    }
}