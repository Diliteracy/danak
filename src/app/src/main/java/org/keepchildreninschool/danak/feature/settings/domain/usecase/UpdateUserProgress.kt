package org.keepchildreninschool.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateUserProgress @Inject constructor(
    private val logger: Logger,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(progress: Int, userId: Long, activeListId: Long): Resource<Unit?> {
        return try {
            settingsRepository.clearUserProgress(userId, activeListId)
            if (progress != 0) {
                settingsRepository.setUserProgress(userId, activeListId, progress)
            }
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_update_user_progress))
        }
    }
}