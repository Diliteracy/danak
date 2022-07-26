package org.onebillion.onecourse.feature.night.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.night.domain.repository.NightRepository
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class IsCurrentTimeInNightHours @Inject constructor(
    private val nightRepository: NightRepository
) {
    operator fun invoke(): Resource<Boolean> {
        return try {
            Resource.Success(
                nightRepository.isCurrentTimeInNightHours()
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_current_time_in_night_hours))
        }
    }
}