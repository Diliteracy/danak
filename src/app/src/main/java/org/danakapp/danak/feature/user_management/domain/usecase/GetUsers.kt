package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.data.toUserWithActiveness
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

/**
 * This class represents an operation to get all users.
 */
class GetUsers @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {
    /**
     * This method is used to get all users.
     *
     * @return A Flow object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    operator fun invoke() = flow {
        try {
            emit(Resource.Loading())
            emit(Resource.Success(userRepository.getUsers().map { it.toUserWithActiveness() }))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_get_all_users)))
        }
    }
}