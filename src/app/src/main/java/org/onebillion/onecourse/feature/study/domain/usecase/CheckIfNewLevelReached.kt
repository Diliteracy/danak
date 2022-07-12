package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class CheckIfNewLevelReached @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_check_if_new_level_reached))
        }
    }
}