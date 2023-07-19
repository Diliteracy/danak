package org.danakapp.danak.feature.study.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.study.domain.model.toUnit
import org.danakapp.danak.feature.study.domain.repository.StudyRepository
import org.danakapp.danak.feature.study.domain.model.Unit
import javax.inject.Inject
import kotlin.math.max


/**
 * The  GetSessionStudyUnits  class is responsible for retrieving study units for a session.
 *
 * @param logger The logger instance used for error reporting.
 * @param studyRepository The repository used to access study data.
 *
 */
class GetSessionStudyUnits @Inject constructor(
    private val logger: Logger,
    private val studyRepository: StudyRepository
) {

    /**
     * Retrieves study units for a session.
     *
     * @param userId The ID of the user.
     * @param listId The ID of the study list.
     * @param sessionUnitCount The number of study units to retrieve for the session.
     * @return A  Resource  object that contains a list of  Unit  objects representing the study units for the session.
     */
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