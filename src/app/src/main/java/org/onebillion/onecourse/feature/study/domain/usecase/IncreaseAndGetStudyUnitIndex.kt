package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class IncreaseAndGetStudyUnitIndex @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Int> {
        try {
            val resultUnitIndex = studyRepository.getStudyUnitIndex(userId, listId) + 1
            studyRepository.setStudyUnitIndex(userId, listId, resultUnitIndex)
            return Resource.Success(resultUnitIndex)
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_get_study_unit_index))
        }
    }
}