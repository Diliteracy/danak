package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import org.onebillion.onecourse.mainui.model.Unit;

@Dao
interface UnitDAO {

    @Insert
    void insertUnit(Unit unit);

    @Query("SELECT * FROM Unit")
    void getAllUnits();
}
