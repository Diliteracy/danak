package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.core.database.entity.UnitListEntity
import org.danakapp.danak.core.database.entity.UnitWithUnitListEntity

@Dao
interface UnitListDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: UnitListEntity?): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnitLists(entity: List<UnitListEntity?>?): List<Long?>?

    @Query("DELETE FROM UnitListEntity WHERE listId = :listId AND step >= :startingStep")
    suspend fun removeRedundantUnitLists(listId: Long, startingStep: Int)

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND level = :level"
    )
    suspend fun getLibraryUnits(listId: Long, level: Int): List<UnitEntity?>?

    @Query("SELECT COUNT() FROM UnitListEntity where listId = :listId")
    suspend fun getUnitCountByListId(listId: Long): Long

    @Query("SELECT DISTINCT COUNT(listId) FROM UnitListEntity where listId = :listId")
    fun getUnitDistinctCountByListId(listId: Long): Long

    @Query(
        "SELECT unitId as id, target, config, params, icon, duration, passThreshold, " +
                "catAudio, lang, ubIndex, awardStar, showBack " +
                "FROM (SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId ORDER BY RANDOM()) GROUP BY target"
    )
    suspend fun getPlayZoneUnits(listId: Long): List<UnitEntity?>?

    @Query(
        "SELECT unitId as id, target, config, params, icon, duration, passThreshold, " +
                "catAudio, lang, ubIndex, awardStar, showBack " +
                "FROM (SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId ORDER BY RANDOM()) GROUP BY level"
    )
    suspend fun getPlayZoneUnitsDistinctByLevel(listId: Long): List<UnitEntity>?

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId AND step = :step")
    suspend fun getUnitList(listId: Long, step: Long): UnitListEntity?

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId AND step = :step")
    suspend fun getUnitList(listId: Long, step: Int): UnitListEntity?

    @get:Query("SELECT DISTINCT id FROM ListEntity WHERE type = 'STUDY'")
    val studyLists: List<Long?>?

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND step >= :startStep AND step < :startStep + :unitCount"
    )
    suspend fun getStudyUnits(listId: Long, startStep: Int, unitCount: Int): List<UnitEntity>

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND step <= :endStepInclusive"
    )
    suspend fun getStudyUnits(listId: Long, endStepInclusive: Int): List<UnitEntity>

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND step >= :startStep AND step < :startStep + :unitCount"
    )
    suspend fun getUnitsWithUnitList(listId: Long, startStep: Int, unitCount: Int): List<UnitWithUnitListEntity>

    @Query(
        "SELECT step FROM UnitListEntity WHERE listId = :listId AND unitId = :unitId"
    )
    suspend fun findUnitStepsInListById(listId: Long, unitId: String): List<Long>

    @Query(
        "SELECT step FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND target = :target"
    )
    suspend fun findUnitStepsInListByTarget(listId: Long, target: String): List<Long>
}