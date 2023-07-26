package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.UnitListRepository
import javax.inject.Inject

/**
 * This class represents a use case for determining whether to update lists and units in the database.
 *
 * It implements the [State] interface and provides a method for invoking the use case.
 *
 * @param logger The logger for reporting errors.
 * @param unitListRepository The repository for retrieving information about unit lists.
 *
 */
class ShouldUpdateListsAndUnitsInDatabase @Inject constructor(
    private val logger: Logger,
    private val unitListRepository: UnitListRepository
) {

    /**
     * Invokes the use case to determine whether to update lists and units in the database.
     *
     * This method calls the [shouldUpdateListsAndUnitsInDatabase] method of the [UnitListRepository].
     * If the method returns true, it returns [State.ShouldUpdateDatabase].
     * Otherwise, it returns [State.ShouldNotUpdateDatabase].
     *
     * @return A [State] object representing the result of the invocation.
     *         Returns [State.ShouldUpdateDatabase] if the database should be updated.
     *         Returns [State.ShouldNotUpdateDatabase] if the database should not be updated.
     *         Returns [State.CheckingFailed] if an error occurs during the determination process.
     * @throws CancellationException if the invocation is cancelled.
     * @see UnitListRepository
     * @see State
     */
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