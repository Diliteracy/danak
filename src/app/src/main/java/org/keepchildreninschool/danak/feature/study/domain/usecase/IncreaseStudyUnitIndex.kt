package org.keepchildreninschool.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class IncreaseStudyUnitIndex @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long) {
        try {
            val resultUnitIndex = studyRepository.getStudyUnitIndex(userId, listId) + 1
            studyRepository.setStudyUnitIndex(userId, listId, resultUnitIndex)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}