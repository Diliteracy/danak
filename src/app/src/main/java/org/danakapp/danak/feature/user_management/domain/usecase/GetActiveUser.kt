package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.data.toUser
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class GetActiveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Resource<User> {
        try {
            val userEntity = userRepository.getActiveUser()
                ?: return Resource.Error(StringResource(R.string.error_get_active_user))
            val user = userEntity.toUser()
            return Resource.Success(user)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_active_user))
        }
    }
}