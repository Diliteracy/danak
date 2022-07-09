package org.onebillion.onecourse.feature.play_zone.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.play_zone.domain.model.PlayZoneUnit
import org.onebillion.onecourse.feature.play_zone.domain.model.toPlayZoneUnit
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class GetSessionPlayZoneUnits @Inject constructor(
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(): Resource<List<PlayZoneUnit>> {
        try {
            val units = playZoneRepository.getDistinctPlayZoneUnits()
                ?: return Resource.Error(StringResource(R.string.error_get_play_zone_units))
            return Resource.Success(units.filterNotNull().map { it.toPlayZoneUnit() })
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_get_play_zone_units))
        }
    }
}