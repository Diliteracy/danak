package org.keepchildreninschool.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.keepchildreninschool.danak.feature.play_zone.domain.model.toDoodleMedia
import org.keepchildreninschool.danak.feature.play_zone.domain.model.toTypeWriteMedia
import org.keepchildreninschool.danak.feature.play_zone.domain.model.toVideoMedia
import org.keepchildreninschool.danak.feature.play_zone.domain.repository.PlayZoneRepository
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