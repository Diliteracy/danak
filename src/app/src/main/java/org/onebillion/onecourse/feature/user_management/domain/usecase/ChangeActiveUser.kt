package org.onebillion.onecourse.feature.user_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class ChangeActiveUser @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_change_active_user))
        }
    }
}