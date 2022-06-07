package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import org.onebillion.onecourse.core.database.entity.UnitEntity;

import java.util.List;

@Dao
public interface UnitDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUnits(List<UnitEntity> units);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUnit(UnitEntity unit);

    @Query("SELECT COUNT(id) FROM UnitEntity")
    long countUnits();

    @Query("DELETE FROM unitentity")
    void deleteAllUnits();

    @Query("SELECT * FROM UnitEntity WHERE id = :id")
    UnitEntity getUnit(String id);
}
