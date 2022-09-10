package org.keepchildreninschool.danak.feature.about_us.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

class ShouldShowAboutUs @Inject constructor(
    private val logger: Logger,
    private val aboutUsRepository: AboutUsRepository
) {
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