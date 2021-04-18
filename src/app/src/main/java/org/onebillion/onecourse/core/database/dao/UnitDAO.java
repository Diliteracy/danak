package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import org.onebillion.onecourse.core.database.entity.UnitEntity;

import java.util.List;

@Dao
public interface UnitDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertUnits(List<UnitEntity> units);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Maybe<Long> insertUnit(UnitEntity unit);

    @Query("SELECT * FROM UnitEntity")
    List<UnitEntity> getAll();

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
