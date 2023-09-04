package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to save a user.
 */
class SaveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {

    /**
     * This method is used to save a user.
     *
     * @param userId The ID of the user. Can be null if creating a new user.
     * @param firstName The first name of the user.
     * @param lastName The last name of the user.
     * @return A Resource object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(
        userId: Long?,
        firstName: String,
        lastName: String
    ): Resource<StringResource> {
        try {
            if (userRepository.isUserExist(firstName, lastName)) {
                return Resource.Error(StringResource(R.string.error_user_already_exist))
            }
            if (userId == null) {
                val createdUserId = userRepository.createUser(firstName, lastName)
                userRepository.changeActiveUser(createdUserId)
                return Resource.Success(StringResource(R.string.user_created))
            } else {
                userRepository.updateUser(userId, firstName, lastName)
                return Resource.Success(StringResource(R.string.user_updated))
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_save_user))
        }
    }
}