package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.model.ListProgress
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

class GetUserProgressInActiveList @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {
    suspend operator fun invoke(userId: Long, activeListId: Long): State {
        return try {
            State.Succeed(userListRepository.getUserProgress(userId, activeListId))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val progress: ListProgress) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}