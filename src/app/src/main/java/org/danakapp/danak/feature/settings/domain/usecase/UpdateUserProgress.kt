package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

class UpdateUserProgress @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke(progress: Int, userId: Long, activeListId: Long): Resource<Unit?> {
        return try {
            userListRepository.clearUserProgress(userId, activeListId)
            if (progress != 0) {
                userListRepository.setUserProgress(userId, activeListId, progress)
            }

            // set user's active list id to -1 so list management opens in next startup
            if (userListRepository.getUnitsCount(activeListId) <= progress) {
                userListRepository.setActiveStudyList(userId, -1)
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