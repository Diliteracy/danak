package org.danakapp.danak.feature.in_app_update.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.date.DayHelper
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.in_app_update.domain.repository.InAppUpdateRepository

import javax.inject.Inject

/**
 * This class represents a set reminder for asking to update tomorrow.
 * It is responsible for setting a reminder to ask the user to update the application on the next day.
 * The reminder is set using the [InAppUpdateRepository] and the [DayHelper] utility class.
 *
 * @property logger The logger used for reporting errors.
 * @property inAppUpdateRepository The repository for in-app updates.
 */
class SetReminderForAskToUpdateTomorrow @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {

    /**
     * Invokes the set reminder operation and returns the state of the operation.
     *
     * @return The state of the set reminder operation.
     */
    operator fun invoke(): State {
        return try {
            inAppUpdateRepository.setReminderForAskToUpdate(DayHelper.getCurrentDay() + 1L)
            State.ReminderSet
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e)
        }
    }

    sealed class State {
        object ReminderSet : State()
        data class Error(val error: Throwable) : State()
    }
}