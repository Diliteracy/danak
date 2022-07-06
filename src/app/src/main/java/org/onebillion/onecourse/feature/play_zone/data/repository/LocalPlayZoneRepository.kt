package org.onebillion.onecourse.feature.play_zone.data.repository

import org.keepchildreninschool.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.core.database.dao.ListDAO
import org.keepchildreninschool.core.database.dao.UnitListDAO
import org.keepchildreninschool.core.database.entity.UnitEntity
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

class LocalPlayZoneRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO,
    private val playZoneMediaManager: PlayZoneMediaManager
) : PlayZoneRepository {
    override suspend fun getDistinctPlayZoneUnits(): List<UnitEntity?>? {
        val playZoneLists = listDAO.getPlayZoneLists()
        return unitListDAO.getPlayZoneUnits(playZoneLists!![0]!!.id)
    }

    override suspend fun getUserPlayZoneMedias(): List<HashMap<String, String>> {
        val medias = playZoneMediaManager.allPlayZoneMedias.map {
            it["borderColor"] = ConfigManager.getInstance().rectColors.random()
            it
        }
        return medias
    }

    override suspend fun deleteUserPlayZoneMedia(playZoneMediaData: HashMap<String, String>) {
        playZoneMediaManager.deletePlayZoneMedia(playZoneMediaData)
    }
}