package org.keepchildreninschool.danak.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class IncreaseStudyUnitIndex @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
        }
    }
}