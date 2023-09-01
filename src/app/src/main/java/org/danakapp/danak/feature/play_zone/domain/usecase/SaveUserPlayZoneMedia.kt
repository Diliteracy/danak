package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.play_zone.domain.model.mediaStringToHashMap
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

/**
 * This class represents a use case for saving user play zone media.
 *
 * It is responsible for invoking the saving of user play zone media through the [PlayZoneRepository].
 *
 * @param logger The logger instance used for reporting errors.
 * @param playZoneRepository The repository instance for accessing play zone data.
 * @see Logger
 * @see PlayZoneRepository
 */
class SaveUserPlayZoneMedia @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {

    /**
     * Saves user play zone media for the specified user ID and media data.
     *
     * This method saves the user play zone media to the [PlayZoneRepository] by converting the media data string to a hash map.
     * The user ID parameter determines which user's media to save.
     * The mediaData parameter contains the media data to be saved.
     *
     * @param userId The ID of the user whose play zone media to save.
     * @param mediaData The media data to be saved.
     * @return A [Resource] object representing the result of the saving operation.
     *         If the saving is successful, a [Resource.Success] object with a null value is returned.
     *         If an error occurs during the saving, a [Resource.Error] object with an error message is returned.
     * @see PlayZoneRepository
     * @see Resource
     */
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