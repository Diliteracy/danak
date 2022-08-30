package org.onebillion.onecourse.feature.play_zone.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.keepchildreninschool.core.cache.PlayZoneMediaManager
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class GetUserPlayZoneMedia @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_play_zone_media))
        }
    }
}