package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import org.onebillion.onecourse.core.database.entity.UnitListEntity;

@Dao
public
interface UnitListDAO {
    @Insert
    long insert(UnitListEntity entity);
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
