package org.keepchildreninschool.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.keepchildreninschool.core.database.entity.UnitEntity
import org.keepchildreninschool.core.database.entity.UnitListEntity

@Dao
interface UnitListDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entity: UnitListEntity?): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUnitLists(entity: List<UnitListEntity?>?): List<Long?>?

    @Query("DELETE FROM UnitListEntity WHERE listId = :listId AND step >= :startingStep")
    fun removeRedundantUnitLists(listId: Long, startingStep: Int)

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND level = :level"
    )
    fun getLibraryUnits(listId: Long, level: Int): List<UnitEntity?>?

    @Query("SELECT COUNT() FROM UnitListEntity where listId = :listId")
    fun getUnitCountByListId(listId: Long): Long

    @Query("SELECT DISTINCT COUNT(listId) FROM UnitListEntity where listId = :listId")
    fun getUnitDistinctCountByListId(listId: Long): Long

    @Query(
        "SELECT * FROM (SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId ORDER BY RANDOM()) GROUP BY target"
    )
    fun getPlayZoneUnits(listId: Long): List<UnitEntity?>?

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId AND step = :step")
    fun getUnitList(listId: Long, step: Long): UnitListEntity?

    @get:Query("SELECT DISTINCT id FROM ListEntity WHERE type = 'STUDY'")
    val studyLists: List<Long?>?

    @Query(
        "SELECT * FROM UnitListEntity JOIN UnitEntity " +
                "ON UnitEntity.id = UnitListEntity.unitId " +
                "WHERE listId = :listId AND step >= :startStep AND step < :startStep + :unitCount"
    )
    fun getStudyUnits(listId: Long, startStep: Int, unitCount: Int): List<UnitEntity?>?

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId")
    fun getUnitsByListId(listId: Long): List<UnitListEntity?>? //    @Insert
    //    @Insert
    //    void createUnitList();
    //    @Delete
    //    void deleteUnitList();
    //    @Update
    //    void updateUnitList();
    //    @Query("")
    //    void getUnitList();
    //    @Query("")
    //    void getAllUnitList();
}