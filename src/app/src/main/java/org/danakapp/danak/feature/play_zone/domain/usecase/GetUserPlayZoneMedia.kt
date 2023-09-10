package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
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

/**
 * This class represents a use case for retrieving user play zone media.
 *
 * It is responsible for invoking the retrieval of user play zone media through the [PlayZoneRepository].
 *
 * @param logger The logger instance used for reporting errors.
 * @param playZoneRepository The repository instance for accessing play zone data.
 * @see Logger
 * @see PlayZoneRepository
 */
class GetUserPlayZoneMedia @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {

    /**
     * Retrieves user play zone media based on the specified user ID.
     *
     * This method retrieves the user play zone media from the [PlayZoneRepository] and maps them to the appropriate media types.
     * The user ID parameter determines which user's media to retrieve.
     *
     * @param userId The ID of the user whose play zone media to retrieve.
     * @return A [Resource] object representing the result of the retrieval operation.
     *         If the retrieval is successful, a [Resource.Success] object with a list of [PlayZoneMedia] objects is returned.
     *         If an error occurs during the retrieval, a [Resource.Error] object with an error message is returned.
     * @see PlayZoneRepository
     * @see Resource
     * @see PlayZoneMedia
     */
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