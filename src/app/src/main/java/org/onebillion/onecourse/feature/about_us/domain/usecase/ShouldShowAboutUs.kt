package org.onebillion.onecourse.feature.about_us.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.about_us.domain.repository.AboutUsRepository
import org.onebillion.onecourse.feature.battery.domain.model.BatteryStatus
import org.onebillion.onecourse.feature.battery.domain.repository.BatteryRepository
import javax.annotation.meta.When
import javax.inject.Inject

class ShouldShowAboutUs @Inject constructor(
    private val aboutUsRepository: AboutUsRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(aboutUsRepository.getShouldShowAboutUs())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_should_show_about_us))
        }
    }
}