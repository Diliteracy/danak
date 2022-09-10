package org.keepchildreninschool.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.play_zone.domain.model.mediaStringToHashMap
import org.keepchildreninschool.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

class SaveUserPlayZoneMedia @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_save_play_zone_media))
        }
    }
}