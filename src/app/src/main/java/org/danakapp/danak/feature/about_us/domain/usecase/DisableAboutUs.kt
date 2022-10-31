package org.danakapp.danak.feature.about_us.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

class DisableAboutUs @Inject constructor(
    private val aboutUsRepository: AboutUsRepository
) {
    operator fun invoke(): Resource<Unit?> {
        return try {
            aboutUsRepository.setShouldShowAboutUs(false)
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_disable_about_us))
        }
    }
}