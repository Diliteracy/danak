package org.danakapp.danak.feature.play_zone.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class DeleteUserPlayZoneMedia @Inject constructor(
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(userId: Long, playZoneMedia: PlayZoneMedia): Resource<Unit?> {
        return try {
            playZoneRepository.deleteUserPlayZoneMedia(userId, playZoneMedia.toHashMap())
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_delete_play_zone_media))
        }
    }
}