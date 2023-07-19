package org.danakapp.danak.feature.about_us.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class provides a use case for checking whether the "about us" feature should be shown.
 *
 * <p>
 * This class is intended to be used as a dependency injection target, and should be injected wherever the feature needs to be checked.
 * </p>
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
     * @return A Resource object that contains the value of the "shouldShowAboutUs" flag if the operation was successful, or an error message if the operation failed.
     */
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(aboutUsRepository.getShouldShowAboutUs())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_should_show_about_us))
        }
    }
}