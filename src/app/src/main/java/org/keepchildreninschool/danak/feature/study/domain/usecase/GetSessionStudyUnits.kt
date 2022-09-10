package org.keepchildreninschool.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.study.domain.model.Unit
import org.keepchildreninschool.danak.feature.study.domain.model.toUnit
import org.keepchildreninschool.danak.feature.study.domain.repository.StudyRepository
import javax.inject.Inject
import kotlin.math.max

class GetSessionStudyUnits @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_session_study_units))
        }
    }
}