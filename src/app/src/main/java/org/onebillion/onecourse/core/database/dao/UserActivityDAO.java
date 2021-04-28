package org.onebillion.onecourse.core.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import org.onebillion.onecourse.core.database.entity.OccurrenceEntity;
import org.onebillion.onecourse.core.database.entity.UserActivityEntity;

import java.util.List;

@Dao
public
interface UserActivityDAO {
    @Insert
    long setUserActivity(UserActivityEntity userActivity);

    @Query("SELECT step FROM USERACTIVITYENTITY " +
            "JOIN UnitListEntity on USERACTIVITYENTITY.unitListId = UnitListEntity.id " +
            "WHERE userId=:userId AND listId=:listId ORDER BY step DESC LIMIT 1" )
    long getLastUserActivityStepInList(long userId, long listId);

    @Query("SELECT COUNT(*) FROM UserActivityEntity JOIN UnitListEntity " +
            "ON UnitListEntity.id = UserActivityEntity.unitListId " +
            "WHERE userId = :userId AND listId = :listId")
    long getUserCompletedUnitsCountInList(long userId, long listId);

    @Query("SELECT listId,Count(*) as 'occurrence' FROM USERACTIVITYENTITY  JOIN UnitListEntity on USERACTIVITYENTITY.unitListId = UnitListEntity.id  WHERE userId=:userId GROUP BY listId")
    List<OccurrenceEntity> getHowManyOfEachListExistInUserActivity(long userId);

    @Query("SELECT skipped FROM UserActivityEntity JOIN UnitListEntity " +
            "ON UnitListEntity.id = UserActivityEntity.unitListId " +
            "WHERE userId = :userId AND listId = :listId AND step >= :startStep AND step <= :endStep")
    List<Boolean> isUnitsSkipped(long userId, long listId, long startStep, long endStep);

    @Query("DELETE FROM UserActivityEntity\n" +
            "  WHERE EXISTS ( SELECT *\n" +
            "                   FROM UnitListEntity S\n" +
            "                  WHERE S.id = UserActivityEntity.unitListId\n" +
            "                        AND userId = :userId" +
            "                        AND listId = :listId)")
    void clearUserActivity(long userId, long listId);

//
//    @Query("SELECT listId,Count(*) as 'occurrence' FROM UnitListEntity WHERE userId=:userId GROUP BY listId")
//    List<OccurrenceEntity> getHowManyOfEachListExistInUnitList(long userId);
}
