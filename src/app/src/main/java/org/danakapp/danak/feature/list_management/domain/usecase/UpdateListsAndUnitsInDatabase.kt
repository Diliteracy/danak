package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class represents a function that updates lists and units in the database.
 *
 * It is used to update the lists and units in the database by calling the necessary methods in the [UnitListRepository].
 *
 * @param logger The logger used for reporting errors.
 * @param unitListRepository The repository for accessing unit list data.
 */
class UpdateListsAndUnitsInDatabase @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {

    /**
     * Updates lists and units in the database.
     *
     * This function is a [Flow] that emits different states during the update process.
     * It starts by emitting [State.UpdateInProgress] to indicate that the update is in progress.
     * It then calls the [updateListsAndUnitsInDatabase] method in the [UnitListRepository] to perform the update.
     * After the update is completed, it emits [State.UpdateCompleted].
     * If an error occurs during the update, it emits [State.UpdateFailed] with the exception that occurred.
     *
     * @return A [Flow] of [State] objects representing the different states during the update process.
     * @throws CancellationException if the operation is cancelled.
     * @see UnitListRepository
     * @see Flow
     * @see State
     */
    operator fun invoke() = flow {
        try {
            emit(State.UpdateInProgress)

            unitListRepository.updateListsAndUnitsInDatabase()

            emit(State.UpdateCompleted)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.UpdateFailed(e))
        }
    }

    sealed class State {
        object UpdateInProgress : State()
        object UpdateCompleted : State()
        data class UpdateFailed(val error: Throwable) : State()
    }
}