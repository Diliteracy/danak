package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.cache.PlayZoneMediaManager
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.model.toDoodleMedia
import org.danakapp.danak.feature.play_zone.domain.model.toTypeWriteMedia
import org.danakapp.danak.feature.play_zone.domain.model.toVideoMedia
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class GetUserPlayZoneMedia @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(userId: Long): Resource<List<PlayZoneMedia>> {
        try {
            val medias = playZoneRepository.getUserPlayZoneMedias(userId).map {
                when (it["type"]) {
                    PlayZoneMediaManager.MEDIA_DOODLE.toString() -> toDoodleMedia(it)
                    PlayZoneMediaManager.MEDIA_TEXT.toString() -> toTypeWriteMedia(it)
                    PlayZoneMediaManager.MEDIA_VIDEO.toString() -> toVideoMedia(it)
                    else -> null
                }
            }
            return Resource.Success(medias.filterNotNull())
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_play_zone_media))
        }
    }
}