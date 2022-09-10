package org.keepchildreninschool.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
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