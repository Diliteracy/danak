package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneMedia
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import javax.inject.Inject

/**
 * This class represents a use case for deleting a user's play zone media.
 *
 * It is responsible for invoking the deletion of a user's play zone media through the [PlayZoneRepository].
 *
 * @param logger The logger instance used for reporting errors.
 * @param playZoneRepository The repository instance for accessing play zone data.
 * @see Logger
 * @see PlayZoneRepository
 */
class DeleteUserPlayZoneMedia @Inject constructor(
    private val logger: Logger,
    private val playZoneRepository: PlayZoneRepository
) {

    /**
     * Deletes a user's play zone media.
     *
     * This method deletes the specified user's play zone media by invoking the [PlayZoneRepository] to perform the deletion.
     * The media to be deleted is specified by the provided user ID and [PlayZoneMedia] object.
     *
     * @param userId The ID of the user.
     * @param playZoneMedia The play zone media to be deleted.
     * @return A [Resource] object representing the result of the deletion operation.
     *         If the deletion is successful, a [Resource.Success] object with a null value is returned.
     *         If an error occurs during the deletion, a [Resource.Error] object with an error message is returned.
     * @see PlayZoneRepository
     * @see Resource
     */
    suspend operator fun invoke(userId: Long, playZoneMedia: PlayZoneMedia): Resource<Unit?> {
        return try {
            playZoneRepository.deleteUserPlayZoneMedia(userId, playZoneMedia.toHashMap())
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_delete_play_zone_media))
        }
    }
}