package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.NightRepository
import javax.inject.Inject

/**
 * Checks if the current time is within the night hours.
 */
class IsCurrentTimeInNightHours @Inject constructor(
    private val logger: Logger,
    private val nightRepository: NightRepository
) {
    operator fun invoke(): State {
        return try {
            if (nightRepository.isCurrentTimeInNightHours())
                State.IsInNightHours
            else
                State.IsNotInNightHours
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object IsInNightHours : State()
        object IsNotInNightHours : State()
        data class Failed(val throwable: Throwable) : State()
    }
}