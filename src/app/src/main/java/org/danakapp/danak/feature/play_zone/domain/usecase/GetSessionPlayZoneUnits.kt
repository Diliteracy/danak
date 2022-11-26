package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.model.toPlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class GetSessionPlayZoneUnits @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(): Resource<List<PlayZoneUnit>> {
        try {
            val units = playZoneRepository.getDistinctPlayZoneUnits()
                ?: return Resource.Error(StringResource(R.string.error_get_play_zone_units))
            return Resource.Success(units.filterNotNull().map { it.toPlayZoneUnit() })
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_play_zone_units))
        }
    }
}