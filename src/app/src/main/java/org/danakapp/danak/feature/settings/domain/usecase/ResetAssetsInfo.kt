package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.repository.AssetsRepository
import javax.inject.Inject

/**
 * This class represents a use case for resetting assets info.
 *
 * @param logger The logger instance used for error reporting.
 * @param assetsRepository The repository for accessing assets data.
 */
class ResetAssetsInfo @Inject constructor(
    private val logger: Logger,
    private val assetsRepository: AssetsRepository
) {

    /**
     * Resets assets info.
     */
    operator fun invoke(): State {
        return try {
            assetsRepository.removeRequiredAssetsInfo()
            assetsRepository.setLastRetrievedAssetsInfoVersionCode(-1)

            State.Succeed
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}