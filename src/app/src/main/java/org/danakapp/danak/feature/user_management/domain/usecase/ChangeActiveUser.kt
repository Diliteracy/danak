package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class ChangeActiveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {
    operator fun invoke(userId: Long): Resource<Unit?> {
        return try {
            userRepository.changeActiveUser(userId)
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_change_active_user))
        }
    }
}