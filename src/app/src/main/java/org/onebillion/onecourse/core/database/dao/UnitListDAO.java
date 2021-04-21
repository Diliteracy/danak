package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import org.onebillion.onecourse.core.database.entity.UnitEntity;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;

import java.util.List;

@Dao
public
interface UnitListDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UnitListEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertUnitLists(List<UnitListEntity> entity);

    @Query("SELECT * FROM UnitListEntity JOIN ListEntity " +
            "ON ListEntity.id = UnitListEntity.listId " +
            "WHERE type='LIBRARY'")
    List<UnitEntity> getLibraryList();



    @Query("SELECT * FROM UnitListEntity JOIN ListEntity " +
            "ON ListEntity.id = UnitListEntity.listId " +
            "WHERE type='PLAYZONE'")
    List<UnitEntity> getPlayZoneList();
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
