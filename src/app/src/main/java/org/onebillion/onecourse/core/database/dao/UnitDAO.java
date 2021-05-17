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


//    @Insert
//    void insertUnit(Unit unit);
//
//    @Delete
//    void deleteUnit(Unit unit);
//
//    @Query("SELECT * FROM UnitEntity")
//    void getAllUnits();
//
//    @Update
//    void updateUnit();
//
//    @Query("SELECT * FROM UnitEntity")
//    void getUnit();
}
