package org.keepchildreninschool.danak.feature.user_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.feature.user_management.data.toUserWithActiveness
import org.keepchildreninschool.danak.feature.user_management.domain.repository.UserRepository
import javax.inject.Inject

class GetUsers @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke() = flow {
        try {
            emit(Resource.Loading())
            emit(Resource.Success(userRepository.getUsers().map { it.toUserWithActiveness() }))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_get_all_users)))
        }
    }
}