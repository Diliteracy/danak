package org.onebillion.onecourse.feature.play_zone.domain.repository

import org.keepchildreninschool.core.database.entity.UnitEntity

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
     * @return a hashmap contains data about play zone medias.
     * each type of media has unique properties.
     */
    suspend fun getUserPlayZoneMedias(): List<HashMap<String, String>>

    /**
     * Deletes a play zone media using given data.
     *
     * @param playZoneMediaData
     */
    suspend fun deleteUserPlayZoneMedia(playZoneMediaData: HashMap<String, String>)
}