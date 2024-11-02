package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to recover a user.
 */
class RecoverUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to recover a user.
     *
     * @param recoveryPhrase The recovery phrase that is set for the user.
     * @param androidId The android id of this device.
     * @return a Flow of State object representing the result of the operation.
     */
    operator fun invoke(recoveryPhrase: String, androidId: String) = flow {
        try {
            emit(State.Loading)

            val recoveredUser = userRepository.recoverUserFromServer(recoveryPhrase, androidId)

            val recoveredUserId: Long
            // result of the operation is UserRecovered unless something happens along the way.
            var state: State =
                State.UserRecovered(recoveredUser.user.firstName, recoveredUser.user.lastName)

            val databaseUser = userRepository.getUserByUniversalId(recoveredUser.user.universalId!!)
            if (databaseUser != null) {
                // if the exact user already exists in database then update it.
                userRepository.updateUser(
                    databaseUser.id,
                    recoveredUser.user.firstName,
                    recoveredUser.user.lastName
                )
                recoveredUserId = databaseUser.id
                state = State.UserUpdated(recoveredUser.user.firstName, recoveredUser.user.lastName)
            } else {
                // if another user with the same name exists then change that user's name
                // before creating a new user with the correct name to avoid conflicts.
                userRepository.getUserByName(
                    recoveredUser.user.firstName,
                    recoveredUser.user.lastName
                )?.let {
                    userRepository.updateUser(
                        it.id,
                        it.firstName,
                        "${it.lastName} ${System.currentTimeMillis()}"
                    )
                    state = State.UserReplaced(
                        recoveredUser.user.firstName,
                        recoveredUser.user.lastName
                    )
                }
                recoveredUserId = userRepository.createUser(
                    recoveredUser.user.firstName,
                    recoveredUser.user.lastName
                )
                userRepository.setUserUniversalId(recoveredUserId, recoveredUser.user.universalId)
            }
            userRepository.updateUserActivity(
                recoveredUserId,
                recoveredUser.activities
            )
            userRepository.changeActiveUser(recoveredUserId)

            emit(state)
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)

            if (e.responseCode == 404) {
                emit(State.InvalidRecoveryPhrase)
            } else {
                emit(State.Failed(e))
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(State.Failed(e))
        }
    }

    sealed class State {
        object Loading : State()
        data class UserRecovered(val firstName: String, val lastName: String) : State()
        data class UserUpdated(val firstName: String, val lastName: String) : State()
        data class UserReplaced(val firstName: String, val lastName: String) : State()
        object InvalidRecoveryPhrase : State()
        data class Failed(val throwable: Throwable) : State()
    }
}