package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

class AdvanceUserProgress @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_advance_user_progress))
        }
    }
}