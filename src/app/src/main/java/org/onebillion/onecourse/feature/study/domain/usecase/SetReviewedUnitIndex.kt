package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class SetReviewedUnitIndex @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long, unitIndex: Int) {
        try {
            studyRepository.setReviewedUnitIndex(userId, listId, unitIndex)
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
        }
    }
}