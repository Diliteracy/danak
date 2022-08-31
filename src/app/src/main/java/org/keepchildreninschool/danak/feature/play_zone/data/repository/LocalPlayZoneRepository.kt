package org.keepchildreninschool.danak.feature.play_zone.data.repository

import org.keepchildreninschool.danak.core.cache.PlayZoneMediaManager
import org.keepchildreninschool.danak.core.database.dao.ListDAO
import org.keepchildreninschool.danak.core.database.dao.UnitListDAO
import org.keepchildreninschool.danak.core.database.entity.UnitEntity
import org.keepchildreninschool.danak.feature.play_zone.domain.repository.PlayZoneRepository
import org.onebillion.onecourse.unit.oc_playzone.PlayZoneMediaUtils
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

    override suspend fun getUserPlayZoneMedias(userId: Long): List<HashMap<String, String>> {
        return playZoneMediaManager.getUserPlayZoneMedias(userId).map {
            it["borderColor"] = ConfigManager.getInstance().rectColors.random()
            it
        }
    }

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

    override suspend fun saveUserPlayZoneMedia(
        userId: Long,
        playZoneMediaData: HashMap<String, String>
    ) {
        playZoneMediaManager.savePlayZoneMedia(userId, playZoneMediaData)
    }
}