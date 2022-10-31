package org.danakapp.danak.feature.user_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.user_management.data.toUserWithActiveness
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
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