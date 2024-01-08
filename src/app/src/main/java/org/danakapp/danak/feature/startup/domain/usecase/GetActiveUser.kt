package org.danakapp.danak.feature.startup.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.startup.data.toUser
import org.danakapp.danak.feature.startup.domain.model.User
import org.danakapp.danak.feature.startup.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to get the active user.
 *
 */
class GetActiveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to get the active user.
     *
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(): State {
        return try {
            val userEntity = userRepository.getActiveUser()!!
            val user = userEntity.toUser()
            State.Succeed(user)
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
        data class Failed(val throwable: Throwable) : State()
    }
}