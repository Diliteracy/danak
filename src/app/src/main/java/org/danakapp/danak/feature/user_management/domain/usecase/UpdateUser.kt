package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to update a user.
 */
class UpdateUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to update a user.
     *
     * @param userId The ID of the user.
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(userId: Long, firstName: String, lastName: String): State {
        try {
            // if an archived user exists with the same name,
            // first rename the archived user to avoid conflict
            userRepository.getUserByName(
                firstName,
                lastName
            )?.let {
                if (it.isArchived) {
                    userRepository.updateUser(
                        it.id,
                        it.firstName,
                        "${it.lastName} ${System.currentTimeMillis()}"
                    )
                } else {
                    return State.UserAlreadyExist
                }
            }

            userRepository.updateUser(userId, firstName, lastName)
            return State.UserUpdated
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Failed(e)
        }
    }

    sealed class State {
        object UserUpdated : State()
        object UserAlreadyExist : State()
        data class Failed(val throwable: Throwable) : State()
    }
}