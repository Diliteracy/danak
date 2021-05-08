package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import org.onebillion.onecourse.core.database.entity.UnitEntity;

import java.util.List;

@Dao
public interface UnitDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUnits(List<UnitEntity> units);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUnit(UnitEntity unit);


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
