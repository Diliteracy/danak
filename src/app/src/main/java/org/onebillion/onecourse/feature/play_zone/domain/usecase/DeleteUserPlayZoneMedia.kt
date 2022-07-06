package org.onebillion.onecourse.feature.play_zone.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class DeleteUserPlayZoneMedia @Inject constructor(
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(playZoneMedia: PlayZoneMedia): Resource<Unit?> {
        try {
            val media = when (playZoneMedia) {
                is Doodle -> playZoneMedia.toHashMap()
                is TypeWrite -> playZoneMedia.toHashMap()
                is Video -> playZoneMedia.toHashMap()
                else -> null
            }
            media?.let {
                playZoneRepository.deleteUserPlayZoneMedia(media)
                return Resource.Success(null)
            }
            return Resource.Error(StringResource(R.string.error_delete_play_zone_media))
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_delete_play_zone_media))
        }
    }
}