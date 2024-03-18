package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to change the active user.
 *
 */
class ChangeActiveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to change the active user.
     *
     * @param userId The ID of the user to be changed.
     * @return State object representing the result of the operation.
     */
    operator fun invoke(userId: Long): State {
        return try {
            userRepository.changeActiveUser(userId)
            State.Succeed
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}