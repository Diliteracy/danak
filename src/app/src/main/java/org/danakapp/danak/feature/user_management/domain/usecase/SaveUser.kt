package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class SaveUser @Inject constructor(
    private val logger: Logger,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: Long?, firstName: String, lastName: String): Resource<StringResource> {
        try {
            if (userRepository.isUserExist(firstName, lastName)) {
                return Resource.Error(StringResource(R.string.error_user_already_exist))
            }
            if (userId == null) {
                userRepository.createUser(firstName, lastName)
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