package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

class GetUserProgressInActiveList @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke(userId: Long, activeListId: Long): Resource<ListProgress> {
        return try {
            Resource.Success(userListRepository.getUserProgress(userId, activeListId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_get_user_progress_in_active_list))
        }
    }
}