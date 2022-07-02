package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class IncreaseStudyUnitIndex @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long) {
        try {
            val resultUnitIndex = studyRepository.getStudyUnitIndex(userId, listId) + 1
            studyRepository.setStudyUnitIndex(userId, listId, resultUnitIndex)
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
        }
    }
}