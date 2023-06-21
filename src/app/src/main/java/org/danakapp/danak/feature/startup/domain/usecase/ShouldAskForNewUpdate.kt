package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.date.DayHelper
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import javax.inject.Inject

class ShouldAskForNewUpdate @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {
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