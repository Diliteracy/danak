package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.domain.repository.InAppUpdateRepository
import javax.inject.Inject

class GetLastAvailableAppVersion @Inject constructor(
    private val logger: Logger,
    private val inAppUpdateRepository: InAppUpdateRepository
) {
    suspend operator fun invoke(): State {
        return try {
            val lastAvailableAppVersion = inAppUpdateRepository.retrieveLastAvailableAppVersion()
            inAppUpdateRepository.setAvailableUpdateVersion(lastAvailableAppVersion)
            return State.Success
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e)
        }
    }

    sealed class State {
        object Success : State()
        data class Error(val error: Throwable) : State()
    }
}