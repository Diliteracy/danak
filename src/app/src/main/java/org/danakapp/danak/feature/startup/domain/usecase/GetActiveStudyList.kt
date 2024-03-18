package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.model.List
import org.danakapp.danak.feature.startup.domain.model.toList
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class represents an operation to retrieve the active study list for a user.
 *
 * It is responsible for retrieving the active study list from the [UnitListRepository] and handling any exceptions that occur during the process.
 *
 * @param logger The logger used for reporting errors.
 * @param unitListRepository The repository for managing study lists.
 */
class GetActiveStudyList @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {

    /**
     * Retrieves the active study list for a user.
     *
     * This method retrieves the active study list for the specified user by invoking the [ListRepository.getActiveStudyList] method.
     *
     * @param userId The ID of the user for whom to retrieve the active study list.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(userId: Long): State {
        return try {
            val listEntity = unitListRepository.getActiveStudyList(userId)
            val list = listEntity!!.toList()
            State.Succeed(list)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val activeStudyList: List) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}