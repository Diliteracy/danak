package org.onebillion.onecourse.feature.play_zone.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class SaveUserPlayZoneMedia @Inject constructor(
    private val playZoneRepository: PlayZoneRepository
) {
    suspend operator fun invoke(userId: Long, mediaData: String): Resource<Unit?> {
        try {
            playZoneRepository.saveUserPlayZoneMedia(userId, mediaStringToHashMap(mediaData))
            return Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_save_play_zone_media))
        }
    }
}