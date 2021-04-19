package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import org.onebillion.onecourse.core.database.entity.UserActivityEntity;

@Dao
public
interface UserActivityDAO {
    @Insert
    long setUserActivity(UserActivityEntity userActivity);

    @Query("SELECT step FROM UserActivityEntity JOIN UnitListEntity " +
            "ON UnitListEntity.id = UserActivityEntity.unitListId " +
            "WHERE userId = :userId AND listId = :listId ORDER BY timeStamp DESC LIMIT 1")
    long getLastUserActivityStepInList(long userId, long listId);

    @Query("SELECT COUNT(*) FROM UserActivityEntity JOIN UnitListEntity " +
            "ON UnitListEntity.id = UserActivityEntity.unitListId " +
            "WHERE userId = :userId AND listId = :listId")
    long getUserCompletedUnitsCountInList(long userId, long listId);
}
