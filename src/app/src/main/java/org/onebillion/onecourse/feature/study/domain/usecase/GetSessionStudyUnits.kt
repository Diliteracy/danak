package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.model.Unit
import org.onebillion.onecourse.feature.study.domain.model.toUnit
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

class GetSessionStudyUnits @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(
        userId: Long,
        listId: Long,
        sessionUnitCount: Int
    ): Resource<List<Unit>> {
        try {
            val result: Resource<List<Unit>>
            val lastCompletedUnitStep = studyRepository.getLastCompletedUnitStep(userId, listId)
            if (studyRepository.isStudyWorkDayChanged(userId, listId)) {
                result = Resource.Success(
                    studyRepository.getStudyUnits(
                        listId,
                        lastCompletedUnitStep + 1,
                        sessionUnitCount
                    ).map { it.toUnit() })
            } else {
                val currentStudyUnitIndex = studyRepository.getStudyUnitIndex(userId, listId)
                val startStep = max(lastCompletedUnitStep - (currentStudyUnitIndex - 2), 1)
                result = Resource.Success(
                    studyRepository.getStudyUnits(
                        listId,
                        startStep,
                        sessionUnitCount
                    ).map { it.toUnit() })
            }
            return result
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_session_study_units))
        }
    }
}