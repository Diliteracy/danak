package org.danakapp.danak.feature.about_us.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class provides a use case for checking whether the "about us" screen should be shown.
 *
 * @param logger An instance of the Logger class to report errors.
 * @param aboutUsRepository An instance of the AboutUsRepository class to retrieve the "shouldShowAboutUs" flag.
 *
 * @see Logger
 * @see AboutUsRepository
 */
class ShouldShowAboutUs @Inject constructor(
    private val logger: Logger,
    private val aboutUsRepository: AboutUsRepository
) {
    /**
     * Checks whether the "about us" feature should be shown by retrieving the "shouldShowAboutUs" flag from the AboutUsRepository.
     *
     * @return State object that indicates should show about us or not, if the operation was successful, or an error if the operation failed.
     */
    operator fun invoke(): State {
        return try {
            if (aboutUsRepository.getShouldShowAboutUs()) {
                State.ShouldShow
            } else {
                State.ShouldNotShow
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object ShouldShow : State()
        object ShouldNotShow : State()
        data class Failed(val throwable: Throwable) : State()
    }
}