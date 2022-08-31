package org.keepchildreninschool.danak.feature.play_zone.domain.repository

import org.keepchildreninschool.danak.core.database.entity.UnitEntity

interface PlayZoneRepository {
    /**
     * Returns at least one unit of each target of play zone units.
     *
     * @return list of distinct play zone units.
     */
    suspend fun getDistinctPlayZoneUnits(): List<UnitEntity?>?

    /**
     * Returns data about user's saved play zone medias.
     *
     * @param userId
     * @return a hashmap contains data about play zone medias.
     * each type of media has unique properties.
     */
    suspend fun getUserPlayZoneMedias(userId: Long): List<HashMap<String, String>>

    /**
     * Deletes a play zone media using given data.
     *
     * @param userId
     * @param playZoneMediaData
     */
    suspend fun deleteUserPlayZoneMedia(userId: Long, playZoneMediaData: HashMap<String, String>)

    /**
     * Saves a new play zone media for user.
     *
     * @param userId
     * @param playZoneMediaData
     */
    suspend fun saveUserPlayZoneMedia(userId: Long, playZoneMediaData: HashMap<String, String>)
}