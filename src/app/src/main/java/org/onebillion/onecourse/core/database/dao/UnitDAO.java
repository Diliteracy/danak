package org.onebillion.onecourse.core.database.dao;

import androidx.room.*;
import org.onebillion.onecourse.mainui.model.Unit;

@Dao
interface UnitDAO {

    @Insert
    void insertUnit(Unit unit);

    @Delete
    void deleteUnit(Unit unit);

    @Query("SELECT * FROM UnitEntity")
    void getAllUnits();

    @Update
    void updateUnit();

    @Query("SELECT * FROM UnitEntity")
    void getUnit();
}
