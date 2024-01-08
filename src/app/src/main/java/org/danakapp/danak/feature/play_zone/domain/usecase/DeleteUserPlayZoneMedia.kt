package org.danakapp.danak.feature.play_zone.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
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
     * @return State object representing the result of the deletion operation.
     */
    suspend operator fun invoke(userId: Long, playZoneMedia: PlayZoneMedia): State {
        return try {
            playZoneRepository.deleteUserPlayZoneMedia(userId, playZoneMedia.toHashMap())
            State.Succeed
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        data class Failed(val throwable: Throwable) : State()
    }
}