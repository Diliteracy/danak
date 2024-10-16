package org.danakapp.danak.feature.play_zone.data.repository

import org.danakapp.danak.core.cache.PlayZoneMediaManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.play_zone.domain.model.PlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.model.toPlayZoneUnit
import org.danakapp.danak.feature.play_zone.domain.repository.PlayZoneRepository
import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

/**
 * This class represents a repository for local play zone data.
 *
 * It is used to retrieve play zone information from the local database.
 *
 * @see PlayZoneRepository
 */
class LocalPlayZoneRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val playZoneMediaManager: PlayZoneMediaManager
) : PlayZoneRepository {

    /**
     * Retrieves a list of distinct play zone units.
     *
     * @return A list of [UnitEntity] objects representing the distinct play zone units.
     *         Returns null if no units are found.
     * @see ListDAO
     * @see UnitListDAO
     * @see UnitEntity
     */
    override suspend fun getDistinctPlayZoneUnits(): List<PlayZoneUnit> {
        val playZoneLists = listDAO.getPlayZoneLists()
        return unitListDAO.getPlayZoneUnitsDistinctByLevel(playZoneLists!![0]!!.id)
            ?.map { it.toPlayZoneUnit() } ?: emptyList()
    }

    /**
     * Retrieves the user play zone medias.
     *
     * This method retrieves the user play zone medias from the [PlayZoneMediaManager] class.
     * It randomly assigns a border color to each media using the [ConfigManager] class.
     *
     * @param userId The ID of the user.
     * @return A list of [HashMap] objects representing the user play zone medias.
     *         Each HashMap contains key-value pairs representing the media properties.
     */
    override suspend fun getUserPlayZoneMedias(userId: Long): List<HashMap<String, String>> {
        return playZoneMediaManager.getUserPlayZoneMedias(userId).map {
            it["borderColor"] = ConfigManager.getInstance().rectColors.random()
            it
        }
    }

    /**
     * Deletes a user play zone media.
     *
     * This method deletes a user play zone media from the [PlayZoneMediaManager] class.
     * The media to be deleted is specified by the provided user ID and play zone media data.
     *
     * @param userId The ID of the user.
     * @param playZoneMediaData A [HashMap] containing the play zone media data.
     *                          The keys and values represent the properties of the media.
     *                          The required keys are "type", "video", "doodle", and "thumbnail".
     *                          The values are the corresponding paths or URLs of the media files.
     * @see PlayZoneMediaManager
     */
    override suspend fun deleteUserPlayZoneMedia(
        userId: Long,
        playZoneMediaData: HashMap<String, String>
    ) {
        playZoneMediaManager.deletePlayZoneMedia(userId, playZoneMediaData)
        when (playZoneMediaData["type"]!!.toInt()) {
            PlayZoneMediaManager.MEDIA_VIDEO -> PlayZoneMediaUtils.deleteMediaFile(
                playZoneMediaData["type"]!!.toInt(),
                playZoneMediaData["video"],
                playZoneMediaData["thumbnail"]
            )

            PlayZoneMediaManager.MEDIA_DOODLE -> PlayZoneMediaUtils.deleteMediaFile(
                playZoneMediaData["type"]!!.toInt(),
                playZoneMediaData["doodle"],
                playZoneMediaData["thumbnail"]
            )

            else -> PlayZoneMediaUtils.deleteMediaFile(
                playZoneMediaData["type"]!!.toInt(),
                null,
                playZoneMediaData["thumbnail"]
            )
        }
    }

    /**
     * Saves a user play zone media.
     *
     * This method saves a user play zone media using the [PlayZoneMediaManager] class.
     * The media to be saved is specified by the provided user ID and play zone media data.
     *
     * @param userId The ID of the user.
     * @param playZoneMediaData A [HashMap] containing the play zone media data.
     *                          The keys and values represent the properties of the media.
     *                          The required keys are "type", "video", "doodle", and "thumbnail".
     *                          The values are the corresponding paths or URLs of the media files.
     * @see PlayZoneMediaManager
     */
    override suspend fun saveUserPlayZoneMedia(
        userId: Long,
        playZoneMediaData: HashMap<String, String>
    ) {
        playZoneMediaManager.savePlayZoneMedia(userId, playZoneMediaData)
    }
}