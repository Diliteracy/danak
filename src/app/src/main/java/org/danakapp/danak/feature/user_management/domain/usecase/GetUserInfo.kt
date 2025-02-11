package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to get user info.
 */
class GetUserInfo @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {
    /**
     * This method is used to get user info.
     *
     * @param userId The id of the user.
     * @return A state representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(userId: Long): State {
        return try {
            val user = userRepository.getUserById(userId)
            if (user == null) {
                State.UserNotFound
            } else {
                State.Succeed(user)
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
        data class Succeed(val user: User) : State()
        object UserNotFound : State()
        data class Failed(val throwable: Throwable) : State()
    }
}