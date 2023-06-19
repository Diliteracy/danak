package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

class ShouldUpdateListsAndUnitsInDatabase @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {
    operator fun invoke(): State {
        return try {
            val shouldUpdateDatabase = unitListRepository.shouldUpdateListsAndUnitsInDatabase()
            if (shouldUpdateDatabase) {
                State.ShouldUpdateDatabase
            } else {
                State.ShouldNotUpdateDatabase
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.CheckingFailed(e)
        }
    }

    sealed class State {
        object ShouldUpdateDatabase : State()
        object ShouldNotUpdateDatabase : State()
        data class CheckingFailed(val error: Throwable) : State()
    }
}