package org.onebillion.onecourse.feature.user_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.user_management.domain.model.User
import org.onebillion.onecourse.feature.user_management.domain.model.toUser
import org.onebillion.onecourse.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class GetActiveUser @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Resource<User> {
        try {
            val userEntity = userRepository.getActiveUser()
                ?: return Resource.Error(StringResource(R.string.error_get_active_user))
            val user = userEntity.toUser()
            return Resource.Success(user)
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_get_active_user))
        }
    }
}