package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.model.ListWithUserProgress
import org.danakapp.danak.feature.list_management.domain.model.toListWithUserProgress
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

/**
 * This class represents an operation to retrieve study lists with progress status for a user.
 *
 * It is responsible for retrieving study lists with progress status from the [ListRepository] and handling any exceptions that occur during the process.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for managing study lists.
 */
class GetStudyListsWithProgressStatus @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Retrieves study lists with progress status for a user.
     *
     * This method retrieves study lists with progress status for the specified user by invoking the [ListRepository.getStudyListsWithUserProgressStatus] method.
     * It then maps each study list to a result object containing the list with user progress and an isActive flag indicating if it is the active study list for the user.
     *
     * @param userId The ID of the user for whom to retrieve the study lists.
     * @return A Flow object representing the result of the operation.
     */
    operator fun invoke(userId: Long) = flow {
        try {
            emit(State.Loading)
            val data = listRepository.getStudyListsWithUserProgressStatus(userId).map {
                val result = it.toListWithUserProgress()
                result.copy(
                    isActive = listRepository.getActiveStudyList(userId)?.id == result.id
                )
            }
            emit(State.Succeed(data))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.Failed(e))
        }
    }

    sealed class State {
        object Loading : State()
        data class Succeed(val lists: List<ListWithUserProgress>) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}