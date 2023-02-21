package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.SettingsRepository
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

            // set user's active list id to -1 so list management opens in next startup
            if (settingsRepository.getUnitsCount(activeListId) <= progress) {
                settingsRepository.setActiveStudyList(userId, -1)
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