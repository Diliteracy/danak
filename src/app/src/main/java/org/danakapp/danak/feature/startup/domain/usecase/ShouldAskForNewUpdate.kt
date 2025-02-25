package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.time.DayHelper
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import javax.inject.Inject

/**
 * This class represents a use case for determining whether to ask for a new update.
 *
 * It implements the [State] interface and provides a method for invoking the use case.
 *
 * @param logger The logger for reporting errors.
 * @param inAppUpdateRepository The repository for retrieving information about in-app updates.
 *
 */
class ShouldAskForNewUpdate @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {

    /**
     * Invokes the use case to determine whether to ask for a new update.
     *
     * This method retrieves the available update version code from the [InAppUpdateRepository] and compares it with the current version code.
     * If the available update version code is less than or equal to the current version code, it returns [State.ShouldNotAskForNewUpdate].
     * If there is a reminder day set and the current day is before the reminder day, it also returns [State.ShouldNotAskForNewUpdate].
     * Otherwise, it returns [State.ShouldAskForNewUpdate].
     *
     * @param currentVersionCode The current version code of the application.
     * @return A [State] object representing the result of the invocation.
     *         Returns [State.ShouldNotAskForNewUpdate] if a new update should not be asked for.
     *         Returns [State.ShouldAskForNewUpdate] if a new update should be asked for.
     *         Returns [State.Error] if an error occurs during the determination process.
     * @throws CancellationException if the invocation is cancelled.
     * @see InAppUpdateRepository
     * @see State
     */
    operator fun invoke(currentVersionCode: Int): State {
        try {
            val availableUpdateVersionCode = inAppUpdateRepository.getAvailableUpdateVersionCode()
                ?: return State.ShouldNotAskForNewUpdate
            if (availableUpdateVersionCode <= currentVersionCode) {
                return State.ShouldNotAskForNewUpdate
            }
            val askToUpdateReminderDay = inAppUpdateRepository.getAskToUpdateReminderDay()
            if (askToUpdateReminderDay != null && DayHelper.getCurrentDay() < askToUpdateReminderDay) {
                return State.ShouldNotAskForNewUpdate
            }
            return State.ShouldAskForNewUpdate
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Error(e)
        }
    }

    sealed class State {
        object ShouldAskForNewUpdate : State()
        object ShouldNotAskForNewUpdate : State()
        data class Error(val error: Throwable) : State()
    }
}