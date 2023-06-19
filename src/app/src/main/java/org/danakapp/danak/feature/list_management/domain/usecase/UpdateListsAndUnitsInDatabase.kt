package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.UnitListRepository
import javax.inject.Inject

class UpdateListsAndUnitsInDatabase @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {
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