package org.danakapp.danak.feature.about_us.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class provides a use case for disabling the "about us" feature.
 *
 * @param logger An instance of the Logger class to report errors.
 * @param aboutUsRepository An instance of the AboutUsRepository class to update the "shouldShowAboutUs" flag.
 *
 * @see Logger
 * @see AboutUsRepository
 */
class DisableAboutUs @Inject constructor(
    private val logger: Logger,
    private val aboutUsRepository: AboutUsRepository
) {
    /**
     * Disables the "about us" feature by setting the "shouldShowAboutUs" flag to false.
     *
     * @return State object that indicates whether the operation was successful or not.
     */
    operator fun invoke(): State {
        return try {
            aboutUsRepository.setShouldShowAboutUs(false)
            State.Disabled
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Disabled : State()
        data class Failed(val throwable: Throwable) : State()
    }
}