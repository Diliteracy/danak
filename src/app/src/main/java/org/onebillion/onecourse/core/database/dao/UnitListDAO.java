package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;

@Dao
interface UnitListDAO {
    @Insert
    void createUnitList();
    @Delete
    void deleteUnitList();
    @Update
    void updateUnitList();
    @Query("")
    void getUnitList();
    @Query("")
    void getAllUnitList();
}
