package org.keepchildreninschool.danak.feature.user_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class SaveUser @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_save_user))
        }
    }
}