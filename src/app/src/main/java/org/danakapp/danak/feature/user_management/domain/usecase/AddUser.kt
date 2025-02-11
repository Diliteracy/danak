package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to add a user.
 */
class AddUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to add a user.
     *
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @return State object representing the result of the operation.
     */
    suspend operator fun invoke(firstName: String, lastName: String): State {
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

            val createdUserId = userRepository.createUser(firstName, lastName)
            userRepository.changeActiveUser(createdUserId)
            return State.UserCreated
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return State.Failed(e)
        }
    }

    sealed class State {
        object UserCreated : State()
        object UserAlreadyExist : State()
        data class Failed(val throwable: Throwable) : State()
    }
}