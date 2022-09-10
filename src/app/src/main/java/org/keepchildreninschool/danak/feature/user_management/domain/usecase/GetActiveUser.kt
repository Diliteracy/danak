package org.keepchildreninschool.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.user_management.data.toUser
import org.keepchildreninschool.danak.feature.user_management.domain.model.User
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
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