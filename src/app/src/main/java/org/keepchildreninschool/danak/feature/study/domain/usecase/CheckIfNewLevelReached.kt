package org.keepchildreninschool.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class CheckIfNewLevelReached @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {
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