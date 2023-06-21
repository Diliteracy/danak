package org.danakapp.danak.feature.in_app_update.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.date.DayHelper
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.in_app_update.domain.repository.InAppUpdateRepository

import javax.inject.Inject

class SetReminderForAskToUpdateTomorrow @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {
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