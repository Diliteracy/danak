package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class GetLastCompletedStudyUnitStep @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Int> {
        try {
            return Resource.Success(studyRepository.getLastCompletedUnitStep(userId, listId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_last_completed_unit_step))
        }
    }
}