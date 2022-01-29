package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;

import java.util.List;

@Dao
public interface UnitListDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UnitListEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertUnitLists(List<UnitListEntity> entity);

    @Query("DELETE FROM UnitListEntity WHERE listId = :listId AND step >= :startingStep")
    void removeRedundantUnitLists(long listId, int startingStep);

    @Query("SELECT * FROM UnitListEntity JOIN UnitEntity " +
            "ON UnitEntity.id = UnitListEntity.unitId " +
            "WHERE listId = :listId AND level = :level")
    List<UnitEntity> getLibraryUnits(long listId, int level);

    @Query("SELECT COUNT() FROM UnitListEntity where listId = :listId")
    long getUnitCountByListId(long listId);

    @Query("SELECT DISTINCT COUNT(listId) FROM UnitListEntity where listId = :listId")
    long getUnitDistinctCountByListId(long listId);

    @Query("SELECT * FROM (SELECT * FROM UnitListEntity JOIN UnitEntity " +
            "ON UnitEntity.id = UnitListEntity.unitId " +
            "WHERE listId = :listId ORDER BY RANDOM()) GROUP BY target")
    List<UnitEntity> getPlayZoneUnits(long listId);

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId AND step = :step")
    UnitListEntity getUnitList(long listId, long step);

    @Query("SELECT DISTINCT id FROM ListEntity WHERE type = 'STUDY'")
    List<Long> getStudyLists();


    @Query("SELECT * FROM UnitListEntity JOIN UnitEntity " +
            "ON UnitEntity.id = UnitListEntity.unitId " +
            "WHERE listId = :listId AND step >= :startStep AND step < :startStep + :unitCount")
    List<UnitEntity> getStudyUnits(long listId, int startStep, int unitCount);


    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId")
    List<UnitListEntity> getUnitsByListId(long listId);
//    @Insert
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
