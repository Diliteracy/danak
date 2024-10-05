package org.danakapp.danak.feature.unit.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.unit.domain.repository.UnitRepository
import javax.inject.Inject

/**
 * This class represents an operation to retrieving
 * the distinct passed units' data of the given user in given list.
 */
class GetDistinctPassedUnitsData @Inject constructor(
    private val logger: Logger,
    private val unitRepository: UnitRepository
) {
    /**
     * This method is used to retrieving
     * the distinct passed units' data of the given user in given list.
     *
     * @param userId The user id that will be used for retrieving passed units.
     * @param listId The list id that will be used for retrieving passed units.
     * @param threshold The threshold that defines how many units will be returned at most
     * starting from the last passed unit. If null then there will be no threshold
     * retrieving everything.
     * @param lastPassedStepOverride If it's not null then this will be recognized as
     * the last step that the user passed in list.
     * @return A State object representing the result of the operation.
     */
    suspend operator fun invoke(
        userId: Long,
        listId: Long,
        threshold: Int? = null,
        lastPassedStepOverride: Int? = null
    ): State {
        return try {
            val passedUnitsData = unitRepository.getUserPassedUnitsInList(
                userId = userId,
                listId = listId,
                threshold = threshold,
                lastPassedStepOverride = lastPassedStepOverride
            )
            return State.PassedUnitsReady(
                passedUnitsData
                    .distinctBy { it.id }
                    .map {
                        mapOf(
                            "id" to it.id,
                            "target" to it.target,
                            "config" to it.config,
                            "params" to it.params
                        )
                    }
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        data class PassedUnitsReady(val passedUnits: List<Map<String, String>>) : State()
        data class Error(val errorMessage: String?) : State()
    }
}